package com.example.data

object PlaygroundTemplates {
    val all: List<PlaygroundTemplate> = listOf(
        PlaygroundTemplate(
            id = "starter_card",
            titleBn = "নিয়ন কাউন্টার",
            titleEn = "Neon Counter",
            subtitleBn = "বেসিক HTML/CSS/JS কার্ড",
            subtitleEn = "Starter interactive card",
            html = """
<div class="card">
  <span class="badge">Coding Studio Live</span>
  <h1>Hello, Developer!</h1>
  <p>Edit HTML, CSS, or JS and press Run.</p>
  <button id="btn">Clicked 0 times</button>
</div>
            """.trimIndent(),
            css = """
body {
  margin: 0;
  min-height: 100vh;
  display: grid;
  place-items: center;
  background: radial-gradient(circle at top, #162238, #0b1220);
  color: #f1f5f9;
  font-family: system-ui, sans-serif;
}
.card {
  width: min(88vw, 340px);
  padding: 28px 24px;
  border-radius: 22px;
  background: rgba(15, 24, 42, 0.9);
  border: 1px solid rgba(34, 211, 238, 0.35);
  box-shadow: 0 20px 50px rgba(0, 0, 0, 0.45);
  text-align: center;
}
.badge {
  display: inline-block;
  padding: 4px 12px;
  border-radius: 999px;
  background: rgba(16, 185, 129, 0.18);
  color: #34d399;
  font-size: 12px;
  font-weight: 600;
}
h1 { margin: 14px 0 8px; font-size: 24px; }
p { margin: 0 0 20px; color: #94a3b8; font-size: 14px; }
button {
  width: 100%;
  padding: 13px 16px;
  border: none;
  border-radius: 14px;
  background: linear-gradient(135deg, #22d3ee, #10b981);
  color: #04262e;
  font-size: 15px;
  font-weight: 700;
  cursor: pointer;
}
            """.trimIndent(),
            js = """
let count = 0;
const btn = document.getElementById('btn');
btn.addEventListener('click', () => {
  count++;
  btn.textContent = `Clicked ${'$'}{count} times`;
  console.log('Button clicked:', count);
});
console.log('Playground ready!');
            """.trimIndent()
        ),
        PlaygroundTemplate(
            id = "todo_app",
            titleBn = "টুডু অ্যাপ",
            titleEn = "Todo App",
            subtitleBn = "টাস্ক যোগ, সম্পন্ন ও ডিলিট",
            subtitleEn = "Add, check, and delete tasks",
            html = """
<div class="app">
  <h2>My Tasks</h2>
  <form id="form">
    <input id="input" placeholder="Add a coding task..." autocomplete="off" />
    <button type="submit">Add</button>
  </form>
  <ul id="list"></ul>
</div>
            """.trimIndent(),
            css = """
* { box-sizing: border-box; }
body {
  margin: 0;
  min-height: 100vh;
  padding: 24px 16px;
  background: #0b1220;
  color: #f1f5f9;
  font-family: system-ui, sans-serif;
}
.app {
  max-width: 380px;
  margin: 0 auto;
  padding: 20px;
  border-radius: 20px;
  background: #121c2e;
  border: 1px solid #243554;
}
h2 { margin: 0 0 14px; color: #22d3ee; }
form { display: flex; gap: 8px; margin-bottom: 14px; }
input {
  flex: 1;
  padding: 10px 12px;
  border-radius: 12px;
  border: 1px solid #243554;
  background: #0b1220;
  color: #f8fafc;
  outline: none;
}
button {
  padding: 10px 16px;
  border: none;
  border-radius: 12px;
  background: #10b981;
  color: #022c22;
  font-weight: 700;
  cursor: pointer;
}
ul { list-style: none; padding: 0; margin: 0; display: grid; gap: 8px; }
li {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 12px;
  border-radius: 12px;
  background: #18253d;
}
li.done span { text-decoration: line-through; color: #64748b; }
li span { cursor: pointer; flex: 1; }
li .del {
  background: transparent;
  color: #fb7185;
  padding: 4px 8px;
  font-size: 16px;
}
            """.trimIndent(),
            js = """
const tasks = [
  { text: 'Build AI Quiz Arena', done: true },
  { text: 'Ship Live Playground', done: false }
];
const list = document.getElementById('list');
const form = document.getElementById('form');
const input = document.getElementById('input');

function render() {
  list.innerHTML = '';
  tasks.forEach((task, idx) => {
    const li = document.createElement('li');
    if (task.done) li.className = 'done';
    const label = document.createElement('span');
    label.textContent = task.text;
    label.onclick = () => {
      task.done = !task.done;
      console.log('Toggled:', task.text, task.done);
      render();
    };
    const del = document.createElement('button');
    del.className = 'del';
    del.textContent = '×';
    del.onclick = () => {
      tasks.splice(idx, 1);
      render();
    };
    li.append(label, del);
    list.appendChild(li);
  });
}

form.addEventListener('submit', (e) => {
  e.preventDefault();
  const value = input.value.trim();
  if (!value) return;
  tasks.push({ text: value, done: false });
  input.value = '';
  console.log('Added task:', value);
  render();
});
render();
            """.trimIndent()
        ),
        PlaygroundTemplate(
            id = "calculator",
            titleBn = "ক্যালকুলেটর",
            titleEn = "Calculator",
            subtitleBn = "আধুনিক গ্রিড ক্যালকুলেটর",
            subtitleEn = "Responsive keypad UI",
            html = """
<div class="calc">
  <div class="screen" id="screen">0</div>
  <div class="grid" id="keys">
    <button class="fn" data-val="C">C</button>
    <button class="fn" data-val="BS">⌫</button>
    <button class="op" data-val="/">÷</button>
    <button class="op" data-val="*">×</button>
    <button data-val="7">7</button>
    <button data-val="8">8</button>
    <button data-val="9">9</button>
    <button class="op" data-val="-">−</button>
    <button data-val="4">4</button>
    <button data-val="5">5</button>
    <button data-val="6">6</button>
    <button class="op" data-val="+">+</button>
    <button data-val="1">1</button>
    <button data-val="2">2</button>
    <button data-val="3">3</button>
    <button class="eq" data-val="=">=</button>
    <button class="wide" data-val="0">0</button>
    <button data-val=".">.</button>
  </div>
</div>
            """.trimIndent(),
            css = """
body {
  margin: 0;
  min-height: 100vh;
  display: grid;
  place-items: center;
  background: #0b1220;
  font-family: system-ui, sans-serif;
}
.calc {
  width: min(90vw, 300px);
  padding: 16px;
  border-radius: 22px;
  background: #121c2e;
  border: 1px solid #243554;
}
.screen {
  min-height: 60px;
  padding: 14px;
  margin-bottom: 12px;
  border-radius: 14px;
  background: #070d18;
  color: #f8fafc;
  font-size: 28px;
  font-weight: 700;
  text-align: right;
  word-break: break-all;
}
.grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 8px;
}
button {
  padding: 16px 0;
  border: none;
  border-radius: 14px;
  background: #1e2d4a;
  color: #f1f5f9;
  font-size: 18px;
  font-weight: 600;
  cursor: pointer;
}
button.op { background: #164e63; color: #22d3ee; }
button.fn { background: #312e81; color: #c7d2fe; }
button.eq { background: #10b981; color: #022c22; grid-row: span 2; }
button.wide { grid-column: span 2; }
            """.trimIndent(),
            js = """
const screen = document.getElementById('screen');
let current = '0';
let operator = null;
let previous = null;
let resetNext = false;

function compute(a, b, op) {
  if (op === '+') return a + b;
  if (op === '-') return a - b;
  if (op === '*') return a * b;
  if (op === '/') return b === 0 ? 'Err' : +(a / b).toFixed(8);
  return b;
}

document.getElementById('keys').addEventListener('click', (e) => {
  const val = e.target.dataset.val;
  if (!val) return;
  if (val === 'C') {
    current = '0'; operator = null; previous = null; resetNext = false;
  } else if (val === 'BS') {
    current = current.length > 1 ? current.slice(0, -1) : '0';
  } else if ('+-*/'.includes(val)) {
    previous = Number(current);
    operator = val;
    resetNext = true;
  } else if (val === '=') {
    if (operator !== null && previous !== null) {
      const result = compute(previous, Number(current), operator);
      console.log(previous, operator, current, '=', result);
      current = String(result);
      operator = null; previous = null; resetNext = true;
    }
  } else {
    if (resetNext || current === '0') {
      current = val === '.' ? '0.' : val;
      resetNext = false;
    } else if (!(val === '.' && current.includes('.'))) {
      current += val;
    }
  }
  screen.textContent = current;
});
            """.trimIndent()
        ),
        PlaygroundTemplate(
            id = "portfolio",
            titleBn = "পোর্টফোলিও কার্ড",
            titleEn = "Portfolio Card",
            subtitleBn = "ডেভেলপার প্রোফাইল লেআউট",
            subtitleEn = "Developer profile showcase",
            html = """
<div class="profile">
  <div class="avatar">SF</div>
  <h1>Sheikh Farid</h1>
  <p class="role">Software Architect • Full-Stack Developer</p>
  <p class="loc">Sirajganj, Bangladesh</p>
  <div class="tags">
    <span>Kotlin</span><span>React</span><span>FastAPI</span><span>AI</span>
  </div>
  <button id="hire">Say Hello</button>
  <div id="status"></div>
</div>
            """.trimIndent(),
            css = """
body {
  margin: 0;
  min-height: 100vh;
  display: grid;
  place-items: center;
  background: linear-gradient(160deg, #0b1220, #111c33);
  color: #f1f5f9;
  font-family: system-ui, sans-serif;
}
.profile {
  width: min(90vw, 330px);
  padding: 28px 22px;
  border-radius: 24px;
  background: rgba(18, 28, 46, 0.92);
  border: 1px solid rgba(34, 211, 238, 0.3);
  text-align: center;
}
.avatar {
  width: 72px;
  height: 72px;
  margin: 0 auto 14px;
  border-radius: 22px;
  display: grid;
  place-items: center;
  background: linear-gradient(135deg, #22d3ee, #10b981);
  color: #04262e;
  font-weight: 800;
  font-size: 26px;
}
h1 { margin: 0; font-size: 22px; }
.role { margin: 6px 0 2px; color: #22d3ee; font-size: 13px; font-weight: 600; }
.loc { margin: 0 0 16px; color: #94a3b8; font-size: 12px; }
.tags { display: flex; flex-wrap: wrap; justify-content: center; gap: 6px; margin-bottom: 18px; }
.tags span {
  padding: 4px 10px;
  border-radius: 999px;
  background: #1e2d4a;
  font-size: 12px;
  color: #e2e8f0;
}
button {
  width: 100%;
  padding: 12px;
  border: none;
  border-radius: 14px;
  background: #22d3ee;
  color: #04262e;
  font-weight: 700;
  cursor: pointer;
}
#status { margin-top: 10px; font-size: 12px; color: #34d399; }
            """.trimIndent(),
            js = """
document.getElementById('hire').addEventListener('click', () => {
  const status = document.getElementById('status');
  status.textContent = 'Thanks for connecting! Let us build something awesome.';
  console.log('Greeting triggered on portfolio card');
});
            """.trimIndent()
        )
    )
}
