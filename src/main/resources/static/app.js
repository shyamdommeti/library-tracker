const $ = selector => document.querySelector(selector);
let page = 0;

async function api(path, method = 'GET', body) {
  const res = await fetch('/api' + path, {
    method,
    headers: body ? { 'Content-Type': 'application/json' } : {},
    body: body ? JSON.stringify(body) : undefined
  });
  const data = res.status === 204 ? null : await res.json();
  if (!res.ok) throw new Error(data.detail || 'Request failed');
  return data;
}

async function run(action) {
  $('#error').textContent = '';
  try {
    await action();
  } catch (e) {
    $('#error').textContent = e.message;
  }
  await load().catch(e => $('#error').textContent = e.message);
}

function item(text, ...buttons) {
  const li = document.createElement('li');
  const p = document.createElement('p');
  p.textContent = text;
  li.append(p, ...buttons);
  return li;
}

function button(label, onClick) {
  const b = document.createElement('button');
  b.textContent = label;
  b.onclick = onClick;
  return b;
}

async function load() {
  const [members, books, loans] = await Promise.all([
    api('/members'),
    api(`/books?page=${page}&q=${encodeURIComponent($('#search').value)}`),
    api('/loans')
  ]);

  const select = $('#member');
  const chosen = select.value;
  select.replaceChildren(...members.map(m => new Option(m.name, m.id)));
  if (chosen) select.value = chosen;

  $('#books').replaceChildren(...books.items.map(book => {
    const status = book.borrower
      ? `with ${book.borrower}, due ${book.dueDate}` + (book.fine ? `, fine Rs ${book.fine}` : '')
      : 'available';
    const action = book.borrower
      ? button('Return', () => run(async () => {
          const loan = await api(`/books/${book.id}/return`, 'POST');
          if (loan.fine) alert(`Collect fine: Rs ${loan.fine}`);
        }))
      : button('Borrow', () => run(() =>
          api(`/books/${book.id}/borrow`, 'POST', { memberId: Number(select.value) || null })));
    const remove = button('Delete', () => {
      if (confirm('Delete this book?')) run(() => api(`/books/${book.id}`, 'DELETE'));
    });
    return item(`${book.title} by ${book.author} - ${status}`, action, remove);
  }));

  $('#pageInfo').textContent = `Page ${page + 1} of ${Math.max(books.totalPages, 1)}`;
  $('#prev').disabled = page === 0;
  $('#next').disabled = page + 1 >= books.totalPages;

  $('#history').replaceChildren(...loans.items.map(l => item(
    `${l.member}: ${l.title}, borrowed ${l.borrowedOn}, ` +
    (l.returnedOn ? `returned ${l.returnedOn}` : `due ${l.dueDate}`) +
    (l.fine ? `, fine Rs ${l.fine}` : ''))));
}

function handleForm(id, path) {
  const form = $(id);
  form.onsubmit = event => {
    event.preventDefault();
    run(async () => {
      await api(path, 'POST', Object.fromEntries(new FormData(form)));
      form.reset();
    });
  };
}

handleForm('#addBook', '/books');
handleForm('#addMember', '/members');
$('#search').oninput = () => { page = 0; run(async () => {}); };
$('#prev').onclick = () => { page--; run(async () => {}); };
$('#next').onclick = () => { page++; run(async () => {}); };
run(async () => {});
