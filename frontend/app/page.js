'use client';
import { useEffect, useState } from 'react';

const tone = (i) => (!i ? 'ok' : i.severity === 'CRITICAL' ? 'bad' : 'warn');

export default function Page() {
  const [token, setToken] = useState('');
  const [data, setData] = useState({ monitors: [], incidents: [], policies: [], stats: {} });
  const [history, setHistory] = useState({});
  const [filter, setFilter] = useState('open');
  const [msg, setMsg] = useState('');
  const [view, setView] = useState('home');
  const [selected, setSelected] = useState(null);
  const { monitors, incidents, policies, stats } = data;

  async function api(path, method = 'GET', body) {
    const res = await fetch('/gw' + path, {
      method,
      headers: { 'Content-Type': 'application/json', ...(token && { Authorization: 'Bearer ' + token }) },
      body: body && JSON.stringify(body),
    });
    if (res.status === 401 && token) setToken('');
    const text = await res.text();
    if (!res.ok) throw new Error(`Erreur ${res.status} ${text.slice(0, 160)}`);
    return text ? JSON.parse(text) : null;
  }
  const run = async (fn) => { try { await fn(); } catch (e) { setMsg(e.message); } };

  async function load() {
    const [m, i, p] = await Promise.all([
      api('/monitor-service/api/monitors'),
      api('/incident-service/api/incidents'),
      api('/monitor-service/api/sla-policies'),
    ]);
    const s = {};
    await Promise.all(m.map(async (x) => {
      s[x.id] = await api(`/incident-service/api/incidents/stats/${x.id}`).catch(() => null);
    }));
    setData({ monitors: m, incidents: i, policies: p, stats: s });
  }
  useEffect(() => { if (token) run(load); }, [token]);

  const submit = (fn) => (e) => {
    e.preventDefault();
    const form = e.target;
    const values = Object.fromEntries(new FormData(form));
    run(async () => { await fn(values); form.reset(); });
  };
  const login = submit(async (v) => {
    setToken((await api('/auth-service/api/auth/signin', 'POST', v)).token);
    setMsg('');
  });
  const addPolicy = submit(async (v) => {
    await api('/monitor-service/api/sla-policies', 'POST', {
      name: v.name, escalationEmail: v.escalationEmail, maxLatencyMs: Number(v.maxLatencyMs),
      minUptimePercent: 99, consecutiveFailuresBeforeAlert: 1,
    });
    setMsg('Règle SLA créée'); await load(); setView('add');
  });
  const addMonitor = submit(async (v) => {
    await api('/monitor-service/api/monitors', 'POST', {
      ...v, slaPolicyId: Number(v.slaPolicyId), httpMethod: 'GET', intervalSeconds: 30,
    });
    setMsg('API ajoutée'); await load(); setView('apis');
  });
  const check = (m) => run(async () => {
    setMsg('Vérification en cours…');
    const r = await api(`/incident-service/api/incidents/checks/${m.id}/run`, 'POST');
    setHistory((h) => ({ ...h, [m.id]: [...(h[m.id] || []), r.check.responseTimeMs].slice(-20) }));
    setMsg(`${m.name} : ${r.outcome} (${r.check.responseTimeMs} ms)`);
    await load();
  });
  const act = (id, action) => run(async () => {
    await api(`/incident-service/api/incidents/${id}/${action}`, 'PATCH'); await load();
  });
  const simulate = (mode) => run(async () => {
    await api(`/demo-target-app/api/demo/simulate-${mode}`, 'POST');
    setMsg(`API de démo en mode ${mode.toUpperCase()}. Cliquez sur « Vérifier ».`);
  });

  const toast = msg && <div className="msg" role="status" onClick={() => setMsg('')}>{msg}</div>;

  if (!token) return (
      <div className="login">
        <form onSubmit={login}>
          <h1>SentinelSLA</h1>
          <p className="soft">Surveillez vos APIs et soyez alerté avant vos utilisateurs.</p>
          <input name="email" type="email" placeholder="Email" aria-label="Email" required />
          <input name="password" type="password" placeholder="Mot de passe" aria-label="Mot de passe" required />
          <button className="primary">Se connecter</button>
        </form>
        {toast}
      </div>
  );

  const open = incidents.filter((i) => i.status !== 'RESOLVED');
  const shown = filter === 'open' ? open : incidents;
  const healthy = monitors.filter((m) => !open.some((i) => i.monitoredServiceId === m.id)).length;
  const percent = monitors.length ? Math.round((healthy / monitors.length) * 100) : 0;
  const pages = [['home', 'Vue d’ensemble'], ['apis', 'Vos APIs'], ['incidents', 'Incidents'], ['add', 'Ajouter une API'], ['sla', 'Nouvelle règle SLA']];
  const kpis = [
    ['APIs surveillées', monitors.length, 'ok', 'apis'],
    ['APIs sans incident', healthy, 'ok', 'apis'],
    ['Incidents ouverts', open.length, open.length ? 'bad' : 'ok', 'incidents'],
    ['Règles SLA', policies.length, 'ok', 'sla'],
  ];

  const incidentCard = (i) => (
      <div key={i.id} className={`card status ${tone(i)}`}>
        <span className="pill">{i.severity}</span> <b>#{i.id} {i.serviceName}</b> <small>{i.status}</small>
        <p>{i.summary}</p>
        <div className="actions">
          {i.status === 'OPEN' && <button onClick={() => act(i.id, 'acknowledge')}>Acquitter</button>}
          {i.status !== 'RESOLVED' && <button onClick={() => act(i.id, 'resolve')}>Résoudre</button>}
        </div>
      </div>
  );

  return (
      <div className="shell">
        <nav>
          <h2>SentinelSLA</h2>
          {pages.map(([id, label]) => (
              <button key={id} className={view === id ? 'on' : ''} onClick={() => setView(id)}>
                {label}{id === 'incidents' && open.length > 0 && <span className="pill bad">{open.length}</span>}
              </button>
          ))}
          <button className="out" onClick={() => setToken('')}>Déconnexion</button>
        </nav>
        <main>
          <h1>{pages.find(([id]) => id === view)[1]}</h1>

          {view === 'home' && (
              <>
                <div className="grid">
                  {kpis.map(([label, value, c, target]) => (
                      <button key={label} className={`card kpi ${c}`} onClick={() => setView(target)}><b>{value}</b>{label}</button>
                  ))}
                </div>
                <div className="card">
                  <h3>État général : {percent} % des APIs sans incident</h3>
                  <div className="meter"><i style={{ width: `${percent}%` }} /></div>
                  <a href="http://localhost:8025" target="_blank">Voir les emails d’alerte</a>
                </div>
                <h3>Derniers incidents ouverts</h3>
                {open.length === 0 ? <p className="card">Tout fonctionne normalement.</p> : open.slice(0, 3).map(incidentCard)}
              </>
          )}

          {view === 'apis' && (
              <>
                <div className="card">
                  <b>Simulateur de l’API de démonstration</b>
                  <div className="actions">
                    {[['up', 'Normal'], ['slow', 'Lent'], ['down', 'En panne']].map(([mode, label]) => (
                        <button key={mode} onClick={() => simulate(mode)}>{label}</button>
                    ))}
                    <button onClick={() => run(load)}>Actualiser</button>
                  </div>
                </div>
                {monitors.length === 0 && <p className="card">Aucune API. Créez une règle SLA puis ajoutez une API.</p>}
                {monitors.map((m) => {
                  const inc = open.find((i) => i.monitoredServiceId === m.id);
                  return (
                      <div key={m.id} className={`card status ${tone(inc)}`}>
                        <span className="pill">{inc ? `Incident ${inc.severity}` : 'Aucun incident'}</span>
                        <h3>{m.name}</h3>
                        <small>{m.targetUrl}</small>
                        <div className="actions"><button className="primary" onClick={() => check(m)}>Vérifier</button><button onClick={() => setSelected(m)}>Statistiques</button></div>
                      </div>
                  );
                })}
              </>
          )}

          {view === 'incidents' && (
              <>
                <div className="actions">
                  <button className={filter === 'open' ? 'primary' : ''} onClick={() => setFilter('open')}>Ouverts</button>
                  <button className={filter === 'all' ? 'primary' : ''} onClick={() => setFilter('all')}>Historique</button>
                </div>
                <br />
                {shown.length === 0 ? <p className="card">Aucun incident à afficher.</p> : shown.map(incidentCard)}
              </>
          )}

          {view === 'add' && (
              <form className="card stack" onSubmit={addMonitor}>
                <label>Nom de l’API<input name="name" required /></label>
                <label>Adresse (URL)<input name="targetUrl" type="url" placeholder="http://localhost:8090/api/demo/probe" required /></label>
                <label>Règle SLA
                  <select name="slaPolicyId" required>
                    {policies.map((p) => <option key={p.id} value={p.id}>{p.name} ({p.maxLatencyMs} ms)</option>)}
                  </select>
                </label>
                <button className="primary">Ajouter l’API</button>
              </form>
          )}

          {view === 'sla' && (
              <>
                <form className="card stack" onSubmit={addPolicy}>
                  <label>Nom de la règle<input name="name" required /></label>
                  <label>Temps de réponse maximal (ms)<input name="maxLatencyMs" type="number" min="1" defaultValue="600" required /></label>
                  <label>Email d’alerte<input name="escalationEmail" type="email" required /></label>
                  <button className="primary">Créer la règle</button>
                </form>
                {policies.map((p) => <div key={p.id} className="card"><b>{p.name}</b><br /><small>Maximum {p.maxLatencyMs} ms</small></div>)}
              </>
          )}
        </main>
        {selected && (() => {
          const s = stats[selected.id];
          const h = history[selected.id] || [];
          const max = Math.max(...h, 1);
          return (
              <dialog ref={(d) => d && !d.open && d.showModal()} onClose={() => setSelected(null)}>
                <h2>{selected.name}</h2>
                <small>{selected.targetUrl}</small>
                {s ? (
                    <div className="grid">
                      <div className="card kpi ok"><b>{s.uptimePercent} %</b>Disponibilité</div>
                      <div className="card kpi ok"><b>{s.averageLatencyMs} ms</b>Temps de réponse moyen</div>
                      <div className={`card kpi ${s.slaCompliant ? 'ok' : 'bad'}`}><b>{s.slaCompliant ? 'Oui' : 'Non'}</b>SLA respecté</div>
                    </div>
                ) : <p>Pas encore de statistiques.</p>}
                <h3>Durée de vos dernières vérifications</h3>
                {h.length === 0 ? <p className="soft">Cliquez sur « Vérifier » pour ajouter une mesure.</p> : (
                    <div className="chart">
                      {h.map((ms, k) => (
                          <div key={k}><small>{ms} ms</small><i style={{ height: `${Math.max(4, (ms / max) * 120)}px` }} /><small>n°{k + 1}</small></div>
                      ))}
                    </div>
                )}
                <div className="actions"><button className="primary" onClick={() => setSelected(null)}>Fermer</button></div>
              </dialog>
          );
        })()}
        {toast}
      </div>
  );
}