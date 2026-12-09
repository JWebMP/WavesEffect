import test from 'node:test';
import assert from 'node:assert/strict';
import fs from 'node:fs';
import path from 'node:path';

const harness = await import(process.env.JWEBMP_BROWSER_HARNESS);
const { assertCleanLoad, closeBrowser } = harness;
// node-waves is standalone: the page framework script (/jwscr) needs jQuery, which this plugin neither declares nor needs
const openFixture = (d, name, options = {}) => harness.openFixture(d, name, { jwScript: false, ...options });
const dir = process.env.PLUGIN_DIR;

test.after(closeBrowser);

/** Presses and holds the real mouse in the middle of the element, returns the number of ripples it now holds. */
async function press(f, selector) {
  const box = await f.page.locator(selector).boundingBox();
  assert.ok(box, 'element not visible: ' + selector);
  await f.page.mouse.move(box.x + box.width / 2, box.y + box.height / 2);
  await f.page.mouse.down();
  return f.page.locator(selector + ' .waves-ripple').count();
}
const release = (f) => f.page.mouse.up();

test('Waves.init from the attach feature makes a ripple on press and removes it after release', async () => {
  const f = await openFixture(dir, 'waves');
  try {
    assertCleanLoad(f);
    assert.equal(await press(f, '#init'), 1, 'one ripple per press');
    assert.ok(await f.page.locator('#init .waves-ripple.waves-rippling').count() === 1, 'it is rippling while held');
    // the ripple starts at the pointer and carries its geometry
    const data = await f.page.locator('#init .waves-ripple').evaluate((r) => ({ x: Number(r.dataset.x), y: Number(r.dataset.y), w: r.parentElement.clientWidth, h: r.parentElement.clientHeight }));
    assert.ok(Math.abs(data.x - data.w / 2) < 2 && Math.abs(data.y - data.h / 2) < 2, 'ripple origin is the pointer: ' + JSON.stringify(data));
    await release(f);
    assert.equal(await f.page.locator('#init .waves-ripple.waves-rippling').count(), 0, 'no longer rippling after release');
    await f.page.waitForFunction(() => !document.querySelector('#init .waves-ripple'), undefined, { timeout: 4000 });
    assert.deepEqual(f.pageErrors, []);
  } finally { await f.close(); }
});

test('an element without the effect class gets no ripple and a press on it is harmless', async () => {
  const f = await openFixture(dir, 'waves');
  try {
    assertCleanLoad(f);
    assert.equal(await press(f, '#plain'), 0);
    await release(f);
    assert.equal(await press(f, '#other'), 0, 'a button the selector does not match gets nothing');
    await release(f);
    assert.equal(await f.page.locator('.waves-ripple').count(), 0);
    assert.deepEqual(f.pageErrors, []);
  } finally { await f.close(); }
});

test('the selector feature adds waves-effect and the effect classes to every match and nothing else', async () => {
  const f = await openFixture(dir, 'waves');
  try {
    assertCleanLoad(f);
    for (const id of ['s1', 's2']) {
      const cls = await f.page.locator('#' + id).evaluate((e) => [...e.classList].sort());
      assert.deepEqual(cls, ['sel', 'waves-circle', 'waves-effect', 'waves-light'], id);
    }
    assert.deepEqual(await f.page.locator('#other').evaluate((e) => [...e.classList]), ['notsel']);
    assert.equal(await press(f, '#s2'), 1, 'attached elements ripple');
    await release(f);
    // a selector that matches nothing is harmless
    assert.equal(await f.page.locator('.nobody-has-this').count(), 0);
  } finally { await f.close(); }
});

test('selectors with quote characters and brackets reach the right elements', async () => {
  const f = await openFixture(dir, 'waves');
  try {
    assertCleanLoad(f);
    assert.deepEqual(await f.page.locator('#apostrophe').evaluate((e) => [...e.classList].sort()), ['waves-effect', 'waves-float']);
    assert.deepEqual(await f.page.locator('#mixed').evaluate((e) => [...e.classList].sort()), ['waves-block', 'waves-effect']);
    assert.equal(await press(f, '#apostrophe'), 1);
    await release(f);
  } finally { await f.close(); }
});

test('disabled by attribute or by class: no ripple; right button: no ripple', async () => {
  const f = await openFixture(dir, 'waves');
  try {
    assertCleanLoad(f);
    // the attach step still decorated them
    assert.ok(await f.page.locator('#offAttr.waves-effect, #offClass.waves-effect').count() === 2);
    // a disabled button swallows pointer events in Chrome, so drive the delegated handler with the event it would get
    const results = await f.page.evaluate(() => ['offAttr', 'offClass'].map((id) => {
      const el = document.getElementById(id);
      el.dispatchEvent(new MouseEvent('mousedown', { bubbles: true, button: 0, clientX: 5, clientY: 5 }));
      return el.querySelectorAll('.waves-ripple').length;
    }));
    assert.deepEqual(results, [0, 0]);
    const right = await f.page.evaluate(() => {
      const el = document.getElementById('init');
      el.dispatchEvent(new MouseEvent('mousedown', { bubbles: true, button: 2 }));
      return el.querySelectorAll('.waves-ripple').length;
    });
    assert.equal(right, 0, 'the context-menu button never starts a ripple');
    assert.deepEqual(f.pageErrors, []);
  } finally { await f.close(); }
});

test('repeating init and attach neither stacks ripples nor classes', async () => {
  const f = await openFixture(dir, 'waves');
  try {
    assertCleanLoad(f);
    await f.page.evaluate(() => { Waves.init(); Waves.init(); Waves.attach('.twice', ['waves-float']); Waves.attach('.sel', ['waves-light']); });
    assert.equal(await press(f, '#second'), 1, 'init called three times still gives one ripple per press');
    await release(f);
    assert.deepEqual(await f.page.locator('#twice').evaluate((e) => [...e.classList].sort()), ['twice', 'waves-effect', 'waves-float']);
    assert.deepEqual(await f.page.locator('#s1').evaluate((e) => [...e.classList].sort()), ['sel', 'waves-circle', 'waves-effect', 'waves-light']);
  } finally { await f.close(); }
});

test('an input is wrapped once so that it can hold the ripple', async () => {
  const f = await openFixture(dir, 'waves');
  try {
    assertCleanLoad(f);
    const info = await f.page.evaluate(() => {
      const input = document.getElementById('inp');
      const p = input.parentElement;
      return { tag: p.tagName, cls: [...p.classList].sort(), inputClass: input.className };
    });
    assert.equal(info.tag, 'I');
    assert.deepEqual(info.cls, ['waves-button', 'waves-effect', 'waves-input-wrapper', 'wv']);
    assert.equal(info.inputClass, 'waves-button-input');
    await f.page.evaluate(() => Waves.attach('#inp', ['waves-button']));
    assert.equal(await f.page.evaluate(() => document.getElementById('inp').parentElement.parentElement.tagName), 'DIV', 'attaching again must not wrap a second time');
    assert.equal(await press(f, 'i.waves-input-wrapper'), 1);
    await release(f);
  } finally { await f.close(); }
});

test('teardown: removing the class, or calming, stops the effect', async () => {
  const f = await openFixture(dir, 'waves');
  try {
    assertCleanLoad(f);
    assert.equal(await press(f, '#init'), 1);
    await f.page.evaluate(() => Waves.calm('#init'));
    await release(f);
    assert.equal(await f.page.locator('#init .waves-ripple.waves-rippling').count(), 0, 'calm ends the rippling');
    await f.page.waitForFunction(() => !document.querySelector('#init .waves-ripple'), undefined, { timeout: 4000 });
    await f.page.evaluate(() => document.getElementById('init').classList.remove('waves-effect'));
    assert.equal(await press(f, '#init'), 0, 'without the class nothing happens');
    await release(f);
    // the library can still start a ripple from code
    await f.page.evaluate(() => Waves.ripple('#second', { wait: 10 }));
    assert.equal(await f.page.locator('#second .waves-ripple').count(), 1);
    assert.deepEqual(f.pageErrors, []);
  } finally { await f.close(); }
});

test('keyboard activation does not ripple and does not break focus handling', async () => {
  const f = await openFixture(dir, 'waves');
  try {
    assertCleanLoad(f);
    await f.page.locator('#init').focus();
    await f.page.keyboard.press('Enter');
    await f.page.keyboard.press('Space');
    assert.equal(await f.page.locator('.waves-ripple').count(), 0, 'waves reacts to the pointer only');
    await f.page.keyboard.press('Tab');
    assert.equal(await f.page.evaluate(() => document.activeElement.id), 'second');
    assert.deepEqual(f.pageErrors, []);
  } finally { await f.close(); }
});

test('the plugin registers an scss file that exists in the npm package (the Angular build compiles it; a link element cannot)', async () => {
  const f = await openFixture(dir, 'waves');
  try {
    for (const rel of ['node-waves/src/scss/waves.scss', 'node-waves/src/js/waves.js', 'node-waves/dist/waves.css']) {
      assert.ok(fs.existsSync(path.join(f.site.nodeModules, rel)), rel + ' must exist in the declared package');
    }
  } finally { await f.close(); }
});

test('a page with the library but no waves feature never initialises waves', async () => {
  const f = await openFixture(dir, 'waves-none');
  try {
    assertCleanLoad(f);
    assert.equal(await press(f, '#lonely'), 0, 'init was never called, so the class alone does nothing');
    await release(f);
    assert.equal(await f.page.evaluate(() => typeof Waves.init), 'function');
  } finally { await f.close(); }
});

test('without waves.js the page fails loudly (regression guard)', async () => {
  const f = await openFixture(dir, 'waves', {
    extraRoutes: { '/node_modules/node-waves/src/js/waves.js': (req, res) => { res.writeHead(404); res.end('gone'); return true; } },
  });
  try {
    assert.ok(f.pageErrors.some((e) => /Waves/.test(e)), 'a missing library must surface as a page error: ' + JSON.stringify(f.pageErrors));
    assert.equal(await f.page.locator('.waves-ripple').count(), 0);
  } finally { await f.close(); }
});
