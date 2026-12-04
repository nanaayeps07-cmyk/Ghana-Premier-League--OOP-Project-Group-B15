// Talks to LeagueServer (Java) and draws the page. All league logic stays in the Java classes.

let state = null;

const $ = id => document.getElementById(id);

// stops text from breaking the page
function esc(text) {
  return String(text).replace(/[&<>"']/g, c =>
    ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
}

function showMessage(text, ok) {
  const box = $('message');
  box.textContent = text;
  box.className = ok ? 'msg' : 'msg error';
}

// ---------- talking to the server ----------
async function loadState() {
  try {
    const res = await fetch('/api/state');
    state = await res.json();
    $('offline').hidden = true;
    render();
  } catch (e) {
    $('offline').hidden = false;
  }
}

async function send(api, formData) {
  const res = await fetch('/api/' + api, {
    method: 'POST',
    headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    body: new URLSearchParams(formData)
  });
  return res.json();
}

// sends the same request several times (used for "add 3 goals")
async function sendMany(api, formData, times) {
  let result;
  for (let i = 0; i < times; i++) {
    result = await send(api, formData);
    if (!result.ok) break;
  }
  return result;
}

// every <form data-api="..."> sends its fields to that part of the Java program
document.querySelectorAll('form[data-api]').forEach(form => {
  form.addEventListener('submit', async e => {
    e.preventDefault();
    try {
      // only the Player Action form has a count box (it is switched off for injury)
      const countBox = form.elements['count'];
      const times = countBox && !countBox.disabled ? Number(countBox.value) : 1;
      const result = await sendMany(form.dataset.api, new FormData(form), times);
      if (result.ok && times > 1) result.message += ' (x' + times + ')';
      showMessage(result.message, result.ok);
      if (result.ok) {
        // keep the matchweek between matches, clear everything else
        const week = form.elements['week'] ? form.elements['week'].value : null;
        form.reset();
        updateCountBox();
        if (week !== null) {
          form.elements['week'].value = week;
        }
      }
      await loadState();
    } catch (err) {
      $('offline').hidden = false;
    }
  });
});

// ---------- tabs ----------
document.querySelectorAll('.tab-btn').forEach(btn => {
  btn.addEventListener('click', () => {
    document.querySelectorAll('.tab-btn').forEach(b => b.classList.remove('active'));
    document.querySelectorAll('.tab').forEach(t => t.classList.remove('active'));
    btn.classList.add('active');
    $(btn.dataset.tab).classList.add('active');
  });
});

$('squadTeam').addEventListener('change', renderSquad);

// "Toggle injury" has no number, so switch the count box off for it
function updateCountBox() {
  const isInjury = document.querySelector('select[name="action"]').value === 'injury';
  $('count').disabled = isInjury;
  $('countLabel').hidden = isInjury;
}
document.querySelector('select[name="action"]').addEventListener('change', updateCountBox);

// ---------- drawing ----------
function render() {
  $('subtitle').textContent = state.league + ' - Season ' + state.season + ' - '
    + state.teams.length + ' teams - ' + state.matchweeks + ' matchweeks';
  renderSelects();
  renderTeams();
  renderSquad();
  renderTable();
  renderFixtures();
  renderActions();
}

// refills the drop downs but keeps what was picked
function renderSelects() {
  const teamOptions = state.teams.map(t => '<option>' + esc(t.name) + '</option>').join('');
  document.querySelectorAll('.team-select').forEach(select => {
    const old = select.value;
    select.innerHTML = teamOptions;
    if (old) select.value = old;
  });

  let playerOptions = '';
  state.teams.forEach(t => t.players.forEach(p => {
    playerOptions += '<option>' + esc(t.name + ' - ' + p.name) + '</option>';
  }));
  const oldPlayer = $('playerSelect').value;
  $('playerSelect').innerHTML = playerOptions;
  if (oldPlayer) $('playerSelect').value = oldPlayer;
}

function renderTeams() {
  if (state.teams.length === 0) {
    $('teamList').innerHTML = '<p class="empty">No teams yet.</p>';
    return;
  }
  let html = '<table><tr><th>Team</th><th>City</th><th>Stadium</th><th>Manager</th><th>Players</th></tr>';
  state.teams.forEach(t => {
    html += '<tr><td>' + esc(t.name) + '</td><td>' + esc(t.city) + '</td><td>' + esc(t.stadium)
      + '</td><td>' + esc(t.manager) + '</td><td>' + t.players.length + '</td></tr>';
  });
  $('teamList').innerHTML = html + '</table>';
}

function renderSquad() {
  const team = state.teams.find(t => t.name === $('squadTeam').value);
  if (!team) {
    $('squad').innerHTML = '<p class="empty">Pick a team.</p>';
    return;
  }
  if (team.players.length === 0) {
    $('squad').innerHTML = '<p class="empty">No players yet.</p>';
    return;
  }
  let html = '<table><tr><th>#</th><th>Name</th><th>Position</th><th>Goals</th><th>Assists</th>'
    + '<th>Cards</th><th>Played</th><th>Rating</th><th>Status</th></tr>';
  team.players.forEach(p => {
    let status = '<span class="badge">Fit</span>';
    if (p.sentOff) status = '<span class="badge bad">Suspended</span>';
    else if (p.injured) status = '<span class="badge bad">Injured</span>';
    html += '<tr><td>' + p.jersey + '</td><td>' + esc(p.name) + '</td><td>' + p.position
      + '</td><td>' + p.goals + '</td><td>' + p.assists + '</td><td>' + p.yellow + 'Y ' + p.red + 'R'
      + '</td><td>' + p.matches + '</td><td>' + p.rating + '</td><td>' + status + '</td></tr>';
  });
  $('squad').innerHTML = html + '</table>';
}

function renderTable() {
  if (state.table.length === 0) {
    $('leagueTable').innerHTML = '<p class="empty">No teams yet.</p>';
    return;
  }
  let html = '<table><tr><th>Pos</th><th>Team</th><th>W</th><th>D</th><th>L</th><th>Pts</th></tr>';
  state.table.forEach((t, i) => {
    html += '<tr><td>' + (i + 1) + '</td><td>' + esc(t.name) + '</td><td>' + t.wins + '</td><td>'
      + t.draws + '</td><td>' + t.losses + '</td><td><b>' + t.points + '</b></td></tr>';
  });
  $('leagueTable').innerHTML = html + '</table>';
}

function renderFixtures() {
  if (state.fixtures.length === 0) {
    $('fixtureList').innerHTML = '<p class="empty">No matches recorded yet.</p>';
    return;
  }
  let html = '';
  state.fixtures.forEach(fx => {
    html += '<h3>Matchweek ' + fx.week + '</h3><table><tr><th>Date</th><th>Home</th><th>Score</th><th>Away</th></tr>';
    fx.matches.forEach(m => {
      html += '<tr><td>' + esc(m.date || '-') + '</td><td>' + esc(m.home) + '</td><td>'
        + m.homeGoals + ' - ' + m.awayGoals + '</td><td>' + esc(m.away) + '</td></tr>';
    });
    html += '</table>';
  });
  $('fixtureList').innerHTML = html;
}

// every player with their action totals, highest first
function renderActions() {
  const rows = [];
  state.teams.forEach(t => t.players.forEach(p => {
    rows.push({ team: t.name, p: p, goalContributions: p.goals + p.assists });
  }));
  if (rows.length === 0) {
    $('actionList').innerHTML = '<p class="empty">No players yet.</p>';
    return;
  }
  rows.sort((a, b) => b.goalContributions - a.goalContributions);

  let html = '<table><tr><th>#</th><th>Player</th><th>Team</th><th>Goals</th><th>Assists</th>'
    + '<th>Yellow</th><th>Red</th><th>goalContributions</th></tr>';
  rows.forEach((r, i) => {
    html += '<tr><td>' + (i + 1) + '</td><td>' + esc(r.p.name) + '</td><td>' + esc(r.team)
      + '</td><td>' + r.p.goals + '</td><td>' + r.p.assists + '</td><td>' + r.p.yellow
      + '</td><td>' + r.p.red + '</td><td><b>' + r.goalContributions + '</b></td></tr>';
  });
  $('actionList').innerHTML = html + '</table>';
}

// every player with their action totals, highest first
function renderActions() {
  const rows = [];
  state.teams.forEach(t => t.players.forEach(p => {
    rows.push({ team: t.name, p: p, goalContributions: p.goals + p.assists });
  }));
  if (rows.length === 0) {
    $('actionList').innerHTML = '<p class="empty">No players yet.</p>';
    return;
  }
  rows.sort((a, b) => b.goalContributions - a.goalContributions);

  let html = '<table><tr><th>#</th><th>Player</th><th>Team</th><th>Goals</th><th>Assists</th>'
    + '<th>Yellow</th><th>Red</th><th>goalContributions</th></tr>';
  rows.forEach((r, i) => {
    html += '<tr><td>' + (i + 1) + '</td><td>' + esc(r.p.name) + '</td><td>' + esc(r.team)
      + '</td><td>' + r.p.goals + '</td><td>' + r.p.assists + '</td><td>' + r.p.yellow
      + '</td><td>' + r.p.red + '</td><td><b>' + r.goalContributions + '</b></td></tr>';
  });
  $('actionList').innerHTML = html + '</table>';
}

loadState();
