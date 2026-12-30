#import "GreenSMNativeLocationTracking.h"

#import <CoreLocation/CoreLocation.h>
#import <sqlite3.h>
#import <string.h>
#import <UIKit/UIKit.h>

static NSString *const kActiveSessionKey = @"green_sm_driver_active_location_session";
static NSString *const kLocationDatabaseName = @"driver-location.sqlite";
static const NSTimeInterval kQueueRetentionSeconds = 15 * 60;

@interface GreenSMNativeLocationTracking () <CLLocationManagerDelegate>
@property(nonatomic, strong) CLLocationManager *locationManager;
@property(nonatomic, copy, nullable) RCTPromiseResolveBlock permissionResolve;
@property(nonatomic, copy, nullable) RCTPromiseRejectBlock permissionReject;
@property(nonatomic, assign) BOOL requestedAlwaysAuthorization;
@property(nonatomic, assign) BOOL trackingActive;
@property(nonatomic, copy, nullable) NSString *activeSessionId;
@property(nonatomic, strong) dispatch_queue_t databaseQueue;
@end

@implementation GreenSMNativeLocationTracking

+ (NSString *)moduleName
{
  return @"NativeLocationTracking";
}

- (instancetype)init
{
  self = [super init];
  if (self) {
    if (NSThread.isMainThread) {
      [self configureLocationManager];
    } else {
      dispatch_sync(dispatch_get_main_queue(), ^{
        [self configureLocationManager];
      });
    }
    _activeSessionId = [[NSUserDefaults standardUserDefaults] stringForKey:kActiveSessionKey];
    _databaseQueue = dispatch_queue_create("com.greensm.driver.location-database", DISPATCH_QUEUE_SERIAL);
    [self prepareDatabase];
  }
  return self;
}

- (std::shared_ptr<facebook::react::TurboModule>)getTurboModule:(const facebook::react::ObjCTurboModule::InitParams &)params
{
  return std::make_shared<facebook::react::NativeLocationTrackingSpecJSI>(params);
}

- (void)getStatus:(RCTPromiseResolveBlock)resolve reject:(RCTPromiseRejectBlock)reject
{
  dispatch_async(dispatch_get_main_queue(), ^{
    CLAuthorizationStatus authorization = self.locationManager.authorizationStatus;
    NSString *permission = [self permissionNameForStatus:authorization];
    BOOL permissionDenied = authorization == kCLAuthorizationStatusDenied || authorization == kCLAuthorizationStatusRestricted;
    BOOL accuracyReduced = self.locationManager.accuracyAuthorization == CLAccuracyAuthorizationReducedAccuracy;
    BOOL locationDisabled = ![CLLocationManager locationServicesEnabled];
    NSString *state = (permissionDenied || accuracyReduced)
      ? @"permission-required"
      : ((locationDisabled && (self.trackingActive || self.activeSessionId.length > 0))
         ? @"degraded"
         : (self.trackingActive ? @"active" : (self.activeSessionId.length > 0 ? @"degraded" : @"stopped")));
    NSString *reason = [state isEqualToString:@"permission-required"]
      ? (accuracyReduced ? @"Precise location access is required for driver tracking." : @"Location permission is denied or restricted.")
      : ([state isEqualToString:@"degraded"]
         ? @"The app was interrupted; reopen the Driver app and restore the Online session."
         : (locationDisabled ? @"Device location services are disabled." : @""));

    NSDictionary *status = @{
      @"state": state,
      @"permission": permission,
      @"lastRecordedAt": self.locationManager.location.timestamp
        ? [[NSISO8601DateFormatter new] stringFromDate:self.locationManager.location.timestamp]
        : (id)[NSNull null],
      @"reason": reason.length > 0 ? reason : (id)[NSNull null]
    };
    resolve([self jsonStringFromObject:status]);
  });
}

- (void)requestPermission:(RCTPromiseResolveBlock)resolve reject:(RCTPromiseRejectBlock)reject
{
  dispatch_async(dispatch_get_main_queue(), ^{
    if (self.permissionResolve != nil) {
      reject(@"E_PERMISSION_IN_PROGRESS", @"A location permission request is already in progress.", nil);
      return;
    }

    CLAuthorizationStatus status = self.locationManager.authorizationStatus;
    if (status == kCLAuthorizationStatusAuthorizedAlways) {
      [self resolveFullAccuracyPermission:resolve];
      return;
    }
    if (status == kCLAuthorizationStatusDenied || status == kCLAuthorizationStatusRestricted) {
      resolve(@"denied");
      return;
    }

    self.permissionResolve = resolve;
    self.permissionReject = reject;
    self.requestedAlwaysAuthorization = NO;

    if (status == kCLAuthorizationStatusNotDetermined) {
      [self.locationManager requestWhenInUseAuthorization];
    } else if (status == kCLAuthorizationStatusAuthorizedWhenInUse) {
      self.requestedAlwaysAuthorization = YES;
      [self.locationManager requestAlwaysAuthorization];
    }
  });
}

- (void)configureLocationManager
{
  self.locationManager = [[CLLocationManager alloc] init];
  self.locationManager.delegate = self;
  self.locationManager.desiredAccuracy = kCLLocationAccuracyNearestTenMeters;
  self.locationManager.distanceFilter = 10.0;
  self.locationManager.activityType = CLActivityTypeAutomotiveNavigation;
  self.locationManager.pausesLocationUpdatesAutomatically = NO;
}

- (void)locationManagerDidChangeAuthorization:(CLLocationManager *)manager
{
  CLAuthorizationStatus status = manager.authorizationStatus;
  BOOL accuracyReduced = manager.accuracyAuthorization == CLAccuracyAuthorizationReducedAccuracy;
  if (self.trackingActive && (status != kCLAuthorizationStatusAuthorizedAlways || accuracyReduced)) {
    [self.locationManager stopUpdatingLocation];
    self.locationManager.allowsBackgroundLocationUpdates = NO;
    self.locationManager.showsBackgroundLocationIndicator = NO;
    self.trackingActive = NO;
  }
  if (self.permissionResolve == nil) {
    return;
  }
  if (status == kCLAuthorizationStatusAuthorizedWhenInUse && !self.requestedAlwaysAuthorization) {
    self.requestedAlwaysAuthorization = YES;
    [manager requestAlwaysAuthorization];
    return;
  }

  if (status == kCLAuthorizationStatusAuthorizedAlways) {
    RCTPromiseResolveBlock resolve = self.permissionResolve;
    self.permissionResolve = nil;
    self.permissionReject = nil;
    [self resolveFullAccuracyPermission:resolve];
  } else if (status == kCLAuthorizationStatusAuthorizedWhenInUse && self.requestedAlwaysAuthorization) {
    RCTPromiseResolveBlock resolve = self.permissionResolve;
    self.permissionResolve = nil;
    self.permissionReject = nil;
    resolve(accuracyReduced ? @"approximate" : @"foreground");
  } else if (status == kCLAuthorizationStatusDenied || status == kCLAuthorizationStatusRestricted) {
    RCTPromiseResolveBlock resolve = self.permissionResolve;
    self.permissionResolve = nil;
    self.permissionReject = nil;
    resolve(@"denied");
  }
}

- (void)start:(NSString *)sessionId resolve:(RCTPromiseResolveBlock)resolve reject:(RCTPromiseRejectBlock)reject
{
  dispatch_async(dispatch_get_main_queue(), ^{
    if ([UIApplication sharedApplication].applicationState != UIApplicationStateActive) {
      reject(@"E_FOREGROUND_REQUIRED", @"Start tracking from the visible Driver app after the driver chooses Online.", nil);
      return;
    }
    if ([sessionId stringByTrimmingCharactersInSet:NSCharacterSet.whitespaceAndNewlineCharacterSet].length == 0) {
      reject(@"E_INVALID_SESSION", @"A non-empty authorized tracking session ID is required.", nil);
      return;
    }
    if (![CLLocationManager locationServicesEnabled]) {
      reject(@"E_LOCATION_DISABLED", @"Enable device location services before going Online.", nil);
      return;
    }
    if (self.locationManager.authorizationStatus != kCLAuthorizationStatusAuthorizedAlways) {
      reject(@"E_LOCATION_PERMISSION", @"Always location permission is required for background driver tracking.", nil);
      return;
    }
    if (self.locationManager.accuracyAuthorization != CLAccuracyAuthorizationFullAccuracy) {
      reject(@"E_LOCATION_PRECISION", @"Precise location access is required before going Online.", nil);
      return;
    }

    self.activeSessionId = sessionId;
    [[NSUserDefaults standardUserDefaults] setObject:sessionId forKey:kActiveSessionKey];
    self.locationManager.allowsBackgroundLocationUpdates = YES;
    self.locationManager.showsBackgroundLocationIndicator = YES;
    [self.locationManager startUpdatingLocation];
    self.trackingActive = YES;
    resolve(nil);
  });
}

- (void)stop:(RCTPromiseResolveBlock)resolve reject:(RCTPromiseRejectBlock)reject
{
  dispatch_async(dispatch_get_main_queue(), ^{
    [self.locationManager stopUpdatingLocation];
    self.locationManager.allowsBackgroundLocationUpdates = NO;
    self.locationManager.showsBackgroundLocationIndicator = NO;
    self.trackingActive = NO;
    self.activeSessionId = nil;
    [[NSUserDefaults standardUserDefaults] removeObjectForKey:kActiveSessionKey];
    dispatch_async(self.databaseQueue, ^{
      resolve(nil);
    });
  });
}

- (void)locationManager:(CLLocationManager *)manager didUpdateLocations:(NSArray<CLLocation *> *)locations
{
  NSString *sessionId = nil;
  @synchronized (self) {
    if (self.trackingActive) sessionId = [self.activeSessionId copy];
  }
  if (sessionId.length == 0) return;

  for (CLLocation *location in locations) {
    NSTimeInterval sampleAge = -[location.timestamp timeIntervalSinceNow];
    if (location.horizontalAccuracy < 0 || location.horizontalAccuracy > 100 ||
        sampleAge > kQueueRetentionSeconds || sampleAge < -60) {
      continue;
    }
    CLLocation *sample = location;
    NSString *session = [sessionId copy];
    dispatch_async(self.databaseQueue, ^{
      [self appendLocation:sample sessionId:session];
    });
  }
}

- (void)locationManager:(CLLocationManager *)manager didFailWithError:(NSError *)error
{
  NSLog(@"[DriverLocation] CoreLocation failed: %@", error.localizedDescription);
}

- (void)getPendingBatch:(double)limit resolve:(RCTPromiseResolveBlock)resolve reject:(RCTPromiseRejectBlock)reject
{
  sqlite3 *database = [self openDatabase];
  if (database == NULL) {
    reject(@"E_LOCATION_QUEUE_READ", @"Unable to open the local location queue.", nil);
    return;
  }

  [self pruneExpiredSamplesInDatabase:database];
  int boundedLimit = (int)MAX(1, MIN(500, limit));
  const char *sql = "SELECT sequence, session_id, latitude, longitude, accuracy_meters, speed_meters_per_second, heading_degrees, recorded_at FROM location_samples ORDER BY sequence ASC LIMIT ?";
  sqlite3_stmt *statement = NULL;
  NSMutableArray *records = [NSMutableArray array];

  if (sqlite3_prepare_v2(database, sql, -1, &statement, NULL) == SQLITE_OK) {
    sqlite3_bind_int(statement, 1, boundedLimit);
    while (sqlite3_step(statement) == SQLITE_ROW) {
      NSMutableDictionary *record = [@{
        @"sequence": @(sqlite3_column_int64(statement, 0)),
        @"sessionId": [NSString stringWithUTF8String:(const char *)sqlite3_column_text(statement, 1)],
        @"latitude": @(sqlite3_column_double(statement, 2)),
        @"longitude": @(sqlite3_column_double(statement, 3)),
        @"recordedAt": [NSString stringWithUTF8String:(const char *)sqlite3_column_text(statement, 7)]
      } mutableCopy];
      [record setObject:sqlite3_column_type(statement, 4) == SQLITE_NULL ? (id)[NSNull null] : @(sqlite3_column_double(statement, 4)) forKey:@"accuracyMeters"];
      [record setObject:sqlite3_column_type(statement, 5) == SQLITE_NULL ? (id)[NSNull null] : @(sqlite3_column_double(statement, 5)) forKey:@"speedMetersPerSecond"];
      [record setObject:sqlite3_column_type(statement, 6) == SQLITE_NULL ? (id)[NSNull null] : @(sqlite3_column_double(statement, 6)) forKey:@"headingDegrees"];
      [records addObject:record];
    }
    sqlite3_finalize(statement);
    sqlite3_close(database);
    resolve([self jsonStringFromObject:records]);
  } else {
    if (statement != NULL) sqlite3_finalize(statement);
    sqlite3_close(database);
    reject(@"E_LOCATION_QUEUE_READ", @"Unable to query pending location samples.", nil);
  }
}

- (void)acknowledgeBatch:(double)sequenceThrough resolve:(RCTPromiseResolveBlock)resolve reject:(RCTPromiseRejectBlock)reject
{
  sqlite3 *database = [self openDatabase];
  if (database == NULL) {
    reject(@"E_LOCATION_QUEUE_ACK", @"Unable to open the local location queue.", nil);
    return;
  }

  sqlite3_stmt *statement = NULL;
  const char *sql = "DELETE FROM location_samples WHERE sequence <= ?";
  if (sqlite3_prepare_v2(database, sql, -1, &statement, NULL) == SQLITE_OK) {
    sqlite3_bind_int64(statement, 1, (sqlite3_int64)MAX(0, sequenceThrough));
    int result = sqlite3_step(statement);
    sqlite3_finalize(statement);
    sqlite3_close(database);
    if (result == SQLITE_DONE) {
      resolve(nil);
    } else {
      reject(@"E_LOCATION_QUEUE_ACK", @"Unable to acknowledge uploaded location samples.", nil);
    }
  } else {
    if (statement != NULL) sqlite3_finalize(statement);
    sqlite3_close(database);
    reject(@"E_LOCATION_QUEUE_ACK", @"Unable to prepare the location queue acknowledgement.", nil);
  }
}

- (void)appendLocation:(CLLocation *)location sessionId:(NSString *)sessionId
{
  sqlite3 *database = [self openDatabase];
  if (database == NULL) return;

  sqlite3_stmt *prune = NULL;
  if (sqlite3_prepare_v2(database, "DELETE FROM location_samples WHERE recorded_at_epoch_ms < ?", -1, &prune, NULL) == SQLITE_OK) {
    sqlite3_bind_int64(prune, 1, (sqlite3_int64)([[NSDate date] timeIntervalSince1970] * 1000.0 - kQueueRetentionSeconds * 1000.0));
    sqlite3_step(prune);
  }
  if (prune != NULL) sqlite3_finalize(prune);

  const char *sql = "INSERT INTO location_samples(session_id, latitude, longitude, accuracy_meters, speed_meters_per_second, heading_degrees, recorded_at, recorded_at_epoch_ms) VALUES(?, ?, ?, ?, ?, ?, ?, ?)";
  sqlite3_stmt *statement = NULL;
  if (sqlite3_prepare_v2(database, sql, -1, &statement, NULL) == SQLITE_OK) {
    NSISO8601DateFormatter *formatter = [NSISO8601DateFormatter new];
    NSString *recordedAt = [formatter stringFromDate:location.timestamp];
    sqlite3_bind_text(statement, 1, sessionId.UTF8String, -1, SQLITE_TRANSIENT);
    sqlite3_bind_double(statement, 2, location.coordinate.latitude);
    sqlite3_bind_double(statement, 3, location.coordinate.longitude);
    sqlite3_bind_double(statement, 4, location.horizontalAccuracy);
    if (location.speed >= 0) sqlite3_bind_double(statement, 5, location.speed); else sqlite3_bind_null(statement, 5);
    if (location.course >= 0) sqlite3_bind_double(statement, 6, location.course); else sqlite3_bind_null(statement, 6);
    sqlite3_bind_text(statement, 7, recordedAt.UTF8String, -1, SQLITE_TRANSIENT);
    sqlite3_bind_int64(statement, 8, (sqlite3_int64)(location.timestamp.timeIntervalSince1970 * 1000.0));
    sqlite3_step(statement);
  }
  if (statement != NULL) sqlite3_finalize(statement);
  sqlite3_close(database);
}

- (void)prepareDatabase
{
  sqlite3 *database = [self openDatabase];
  if (database == NULL) return;
  const char *schema =
    "CREATE TABLE IF NOT EXISTS location_samples ("
    "sequence INTEGER PRIMARY KEY AUTOINCREMENT,"
    "session_id TEXT NOT NULL,"
    "latitude REAL NOT NULL,"
    "longitude REAL NOT NULL,"
    "accuracy_meters REAL,"
    "speed_meters_per_second REAL,"
    "heading_degrees REAL,"
    "recorded_at TEXT NOT NULL,"
    "recorded_at_epoch_ms INTEGER NOT NULL DEFAULT 0);"
    "CREATE INDEX IF NOT EXISTS idx_location_samples_session_sequence ON location_samples(session_id, sequence);";
  sqlite3_exec(database, schema, NULL, NULL, NULL);

  BOOL hasEpochColumn = NO;
  sqlite3_stmt *columns = NULL;
  if (sqlite3_prepare_v2(database, "PRAGMA table_info(location_samples)", -1, &columns, NULL) == SQLITE_OK) {
    while (sqlite3_step(columns) == SQLITE_ROW) {
      const char *columnName = (const char *)sqlite3_column_text(columns, 1);
      if (columnName != NULL && strcmp(columnName, "recorded_at_epoch_ms") == 0) {
        hasEpochColumn = YES;
        break;
      }
    }
  }
  if (columns != NULL) sqlite3_finalize(columns);
  if (!hasEpochColumn) {
    sqlite3_exec(database, "ALTER TABLE location_samples ADD COLUMN recorded_at_epoch_ms INTEGER NOT NULL DEFAULT 0", NULL, NULL, NULL);
    sqlite3_exec(database, "UPDATE location_samples SET recorded_at_epoch_ms = CAST(strftime('%s', recorded_at) AS INTEGER) * 1000 WHERE recorded_at_epoch_ms = 0", NULL, NULL, NULL);
  }
  sqlite3_exec(database, "CREATE INDEX IF NOT EXISTS idx_location_samples_recorded_at ON location_samples(recorded_at_epoch_ms)", NULL, NULL, NULL);
  sqlite3_close(database);
}

- (void)pruneExpiredSamplesInDatabase:(sqlite3 *)database
{
  sqlite3_stmt *statement = NULL;
  if (sqlite3_prepare_v2(database, "DELETE FROM location_samples WHERE recorded_at_epoch_ms < ?", -1, &statement, NULL) == SQLITE_OK) {
    sqlite3_bind_int64(statement, 1, (sqlite3_int64)([[NSDate date] timeIntervalSince1970] * 1000.0 - kQueueRetentionSeconds * 1000.0));
    sqlite3_step(statement);
  }
  if (statement != NULL) sqlite3_finalize(statement);
}

- (sqlite3 *)openDatabase
{
  NSURL *directory = [[[NSFileManager defaultManager] URLsForDirectory:NSApplicationSupportDirectory inDomains:NSUserDomainMask] firstObject];
  if (directory == nil) return NULL;
  [[NSFileManager defaultManager] createDirectoryAtURL:directory withIntermediateDirectories:YES attributes:nil error:nil];
  NSURL *databaseURL = [directory URLByAppendingPathComponent:kLocationDatabaseName];
  sqlite3 *database = NULL;
  if (sqlite3_open(databaseURL.path.UTF8String, &database) != SQLITE_OK) {
    if (database != NULL) sqlite3_close(database);
    return NULL;
  }
  sqlite3_busy_timeout(database, 3000);
  [[NSFileManager defaultManager] setAttributes:@{NSFileProtectionKey: NSFileProtectionCompleteUntilFirstUserAuthentication}
                                    ofItemAtPath:databaseURL.path
                                           error:nil];
  [databaseURL setResourceValue:@YES forKey:NSURLIsExcludedFromBackupKey error:nil];
  return database;
}

- (void)resolveFullAccuracyPermission:(RCTPromiseResolveBlock)resolve
{
  if (@available(iOS 14.0, *)) {
    if (self.locationManager.accuracyAuthorization == CLAccuracyAuthorizationFullAccuracy) {
      resolve(@"background");
      return;
    }
    [self.locationManager requestTemporaryFullAccuracyAuthorizationWithPurposeKey:@"DriverNavigation" completion:^(NSError * _Nullable error) {
      dispatch_async(dispatch_get_main_queue(), ^{
        resolve(self.locationManager.accuracyAuthorization == CLAccuracyAuthorizationFullAccuracy ? @"background" : @"approximate");
      });
    }];
  } else {
    resolve(@"background");
  }
}

- (NSString *)permissionNameForStatus:(CLAuthorizationStatus)status
{
  if (@available(iOS 14.0, *)) {
    if ((status == kCLAuthorizationStatusAuthorizedAlways || status == kCLAuthorizationStatusAuthorizedWhenInUse) &&
        self.locationManager.accuracyAuthorization == CLAccuracyAuthorizationReducedAccuracy) {
      return @"approximate";
    }
  }
  switch (status) {
    case kCLAuthorizationStatusAuthorizedAlways: return @"background";
    case kCLAuthorizationStatusAuthorizedWhenInUse: return @"foreground";
    case kCLAuthorizationStatusDenied:
    case kCLAuthorizationStatusRestricted: return @"denied";
    default: return @"not-determined";
  }
}

- (NSString *)jsonStringFromObject:(id)object
{
  NSData *data = [NSJSONSerialization dataWithJSONObject:object options:NSJSONWritingFragmentsAllowed error:nil];
  return data != nil ? [[NSString alloc] initWithData:data encoding:NSUTF8StringEncoding] : @"{}";
}

@end
