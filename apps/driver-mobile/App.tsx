import { StatusBar, StyleSheet, Text, View } from 'react-native';
import { SafeAreaProvider, SafeAreaView } from 'react-native-safe-area-context';

export default function App() {
  return (
    <SafeAreaProvider>
      <StatusBar barStyle="dark-content" backgroundColor="#f5faf7" />
      <SafeAreaView style={styles.screen}>
        <View style={styles.header}>
          <View style={styles.brandMark}>
            <Text style={styles.brandLetter}>G</Text>
          </View>
          <Text style={styles.brand}>GREEN SM DRIVER</Text>
          <Text style={styles.foundation}>FOUNDATION</Text>
        </View>

        <View style={styles.content}>
          <Text style={styles.eyebrow}>DRIVER APPLICATION</Text>
          <Text style={styles.title}>Your next journey starts here.</Text>
          <Text style={styles.description}>
            The mobile foundation is initialized. Driver identity, availability,
            trip workflows, and native location tracking will be added in their
            dedicated phases.
          </Text>
          <View style={styles.notice}>
            <View style={styles.dot} />
            <Text style={styles.noticeText}>Location tracking is not active</Text>
          </View>
        </View>
        <Text style={styles.footer}>Green SM Platform · Driver Mobile</Text>
      </SafeAreaView>
    </SafeAreaProvider>
  );
}

const styles = StyleSheet.create({
  screen: { flex: 1, backgroundColor: '#f5faf7', paddingHorizontal: 24 },
  header: { height: 64, flexDirection: 'row', alignItems: 'center', gap: 10 },
  brandMark: {
    width: 34, height: 34, borderRadius: 10, backgroundColor: '#24c77a',
    alignItems: 'center', justifyContent: 'center',
  },
  brandLetter: { color: '#062414', fontSize: 19, fontWeight: '900' },
  brand: { color: '#102b20', fontSize: 11, fontWeight: '900', letterSpacing: 1.5 },
  foundation: {
    marginLeft: 'auto', color: '#718579', fontSize: 9, fontWeight: '800',
    letterSpacing: 1.2,
  },
  content: { flex: 1, justifyContent: 'center', paddingBottom: 40 },
  eyebrow: { color: '#159b5c', fontSize: 11, fontWeight: '900', letterSpacing: 2 },
  title: {
    maxWidth: 440, marginTop: 18, color: '#102b20', fontSize: 42,
    lineHeight: 48, fontWeight: '900', letterSpacing: -1.8,
  },
  description: { maxWidth: 440, marginTop: 18, color: '#62766a', fontSize: 16, lineHeight: 25 },
  notice: {
    alignSelf: 'flex-start', flexDirection: 'row', alignItems: 'center',
    gap: 9, marginTop: 24, paddingHorizontal: 14, paddingVertical: 11,
    borderRadius: 30, borderWidth: 1, borderColor: '#dce9e1',
    backgroundColor: '#ffffff',
  },
  dot: { width: 8, height: 8, borderRadius: 4, backgroundColor: '#9aa9a0' },
  noticeText: { color: '#586b60', fontSize: 12, fontWeight: '700' },
  footer: { paddingBottom: 20, color: '#8a9a90', fontSize: 10 },
});
