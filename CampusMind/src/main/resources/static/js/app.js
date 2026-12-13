// Show the chosen PDF's name and reject files over 20 MB before uploading.
const fileInput = document.getElementById('file');
if (fileInput) {
  fileInput.addEventListener('change', () => {
    const file = fileInput.files[0];
    const tooBig = file && file.size > 20 * 1024 * 1024;
    document.getElementById('filename').textContent = tooBig
      ? 'That file is larger than 20 MB. Choose a smaller PDF.'
      : file ? 'Selected: ' + file.name : 'No file selected.';
    if (tooBig) fileInput.value = '';
  });
}

// Ask before deleting.
document.querySelectorAll('form[data-confirm]').forEach(form =>
  form.addEventListener('submit', event => {
    if (!confirm(form.dataset.confirm)) event.preventDefault();
  }));

// Loading indicator for AI requests, and no double submits.
document.querySelectorAll('form[data-loading]').forEach(form =>
  form.addEventListener('submit', () => {
    form.querySelector('button').disabled = true;
    const status = document.createElement('p');
    status.className = 'loading';
    status.setAttribute('role', 'status');
    status.textContent = form.dataset.loading + '. This can take up to a minute.';
    form.appendChild(status);
  }));

// Re-enable the form if the student comes back with the browser's Back button.
window.addEventListener('pageshow', event => { if (event.persisted) location.reload(); });
