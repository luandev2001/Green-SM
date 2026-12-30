const capabilities = [
  'Application shell and typed build pipeline',
  'Feature modules will be added behind approved API contracts',
  'Authentication and authorization are not implemented yet',
];

export default function App() {
  return (
    <main className="shell">
      <div className="topbar">
        <span className="brand-mark">G</span>
        <span>GREEN SM</span>
        <span className="environment">FOUNDATION</span>
      </div>

      <section className="hero">
        <p className="eyebrow">PASSENGER EXPERIENCE</p>
        <h1>Move with confidence</h1>
        <p className="intro">
          The passenger application foundation is ready for feature development.
        </p>
        <div className="status">
          <span className="status-dot" />
          UI foundation initialized
        </div>
      </section>

      <section className="capabilities" aria-label="Foundation status">
        {capabilities.map((capability, index) => (
          <article className="capability" key={capability}>
            <span className="number">0{index + 1}</span>
            <p>{capability}</p>
          </article>
        ))}
      </section>

      <footer>Green SM Platform · Passenger Web Foundation</footer>
    </main>
  );
}
