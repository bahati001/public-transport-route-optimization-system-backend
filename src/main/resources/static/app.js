const resources = document.getElementById('resource');
const records = document.getElementById('records');
const message = document.getElementById('message');
const statusText = document.getElementById('statusText');
const statusDot = document.getElementById('statusDot');

async function checkStatus() {
  try {
    const response = await fetch('/api/status');
    if (!response.ok) throw new Error(`Status request returned ${response.status}`);
    const data = await response.json();
    statusText.textContent = `${data.project || 'Application'} — ${data.status || 'running'}`;
    statusDot.className = 'dot online';
  } catch (error) {
    statusText.textContent = 'Application status could not be checked.';
    statusDot.className = 'dot offline';
  }
}

async function loadRecords() {
  const resource = resources.value;
  records.textContent = 'Loading…';
  message.textContent = `Requesting /api/${resource}/all`;
  try {
    const response = await fetch(`/api/${resource}/all`, { headers: { Accept: 'application/json' } });
    if (!response.ok) throw new Error(`Request failed with HTTP ${response.status}`);
    const data = await response.json();
    records.textContent = JSON.stringify(data, null, 2);
    message.textContent = `Loaded ${Array.isArray(data) ? data.length : 1} response item(s).`;
  } catch (error) {
    records.textContent = 'Could not load records. Confirm PostgreSQL is running and application.properties has the correct database credentials.

' + error.message;
    message.textContent = 'Request did not complete.';
  }
}

document.getElementById('loadBtn').addEventListener('click', loadRecords);
document.getElementById('refreshBtn').addEventListener('click', () => { checkStatus(); loadRecords(); });
checkStatus();
