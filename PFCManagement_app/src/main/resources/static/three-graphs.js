(function () {
  function fallbackBar(host, values, colors) {
    host.innerHTML = '';
    const cv = document.createElement('canvas');
    cv.width = host.clientWidth || 900;
    cv.height = host.clientHeight || 320;
    host.appendChild(cv);
    const ctx = cv.getContext('2d');
    const max = Math.max(1, ...values);
    const pad = 24;
    const w = cv.width - pad * 2;
    const h = cv.height - pad * 2;
    values.forEach(function (v, i) {
      const bw = w / values.length * 0.68;
      const x = pad + i * (w / values.length) + (w / values.length - bw) / 2;
      const bh = Math.max(8, (Math.max(0, v) / max) * h);
      ctx.fillStyle = colors[i % colors.length];
      ctx.fillRect(x, cv.height - pad - bh, bw, bh);
    });
  }

  function fallbackCompare(host, actual, goal, defs) {
    host.innerHTML = '';
    const cv = document.createElement('canvas');
    cv.width = host.clientWidth || 900;
    cv.height = host.clientHeight || 340;
    host.appendChild(cv);
    const ctx = cv.getContext('2d');

    const allVals = defs.flatMap(function (d) {
      return [Number(actual[d.key]) || 0, Number(goal[d.key]) || 0];
    });
    const max = Math.max(1, ...allVals);
    const padL = 42;
    const padR = 24;
    const padT = 20;
    const padB = 40;
    const w = cv.width - padL - padR;
    const h = cv.height - padT - padB;

    ctx.clearRect(0, 0, cv.width, cv.height);
    ctx.fillStyle = '#ffffff';
    ctx.fillRect(0, 0, cv.width, cv.height);

    ctx.strokeStyle = '#d8e1ee';
    ctx.lineWidth = 1;
    for (let i = 0; i <= 4; i++) {
      const y = padT + (h * i) / 4;
      ctx.beginPath();
      ctx.moveTo(padL, y);
      ctx.lineTo(cv.width - padR, y);
      ctx.stroke();

      const val = Math.round(max - (max * i) / 4);
      ctx.fillStyle = '#667b93';
      ctx.font = '11px Noto Sans JP';
      ctx.fillText(String(val), 8, y + 4);
    }

    const groupW = w / defs.length;
    defs.forEach(function (d, i) {
      const gx = padL + i * groupW;
      const center = gx + groupW / 2;
      const bw = Math.min(20, groupW * 0.18);
      const gap = 7;

      const cur = Number(actual[d.key]) || 0;
      const tgt = Number(goal[d.key]) || 0;
      const curH = (cur / max) * h;
      const tgtH = (tgt / max) * h;

      ctx.fillStyle = d.currentCss;
      ctx.fillRect(center - bw - gap / 2, padT + (h - curH), bw, curH);
      ctx.fillStyle = d.targetCss;
      ctx.fillRect(center + gap / 2, padT + (h - tgtH), bw, tgtH);

      ctx.fillStyle = '#22364d';
      ctx.font = '700 12px Noto Sans JP';
      ctx.textAlign = 'center';
      ctx.fillText(d.label, center, cv.height - 20);
      ctx.font = '600 10px Noto Sans JP';
      ctx.fillText(cur + ' / ' + tgt, center, cv.height - 8);
    });
  }

  function fallbackHistory(host, rows) {
    host.innerHTML = '';
    const cv = document.createElement('canvas');
    cv.width = host.clientWidth || 900;
    cv.height = host.clientHeight || 340;
    host.appendChild(cv);
    const ctx = cv.getContext('2d');

    const max = Math.max(
      1,
      ...rows.map(function (r) {
        return Math.max(Number(r.protein) || 0, Number(r.fat) || 0, Number(r.carbohydrate) || 0);
      })
    );

    const padL = 42;
    const padR = 20;
    const padT = 20;
    const padB = 36;
    const w = cv.width - padL - padR;
    const h = cv.height - padT - padB;

    ctx.clearRect(0, 0, cv.width, cv.height);
    ctx.fillStyle = '#ffffff';
    ctx.fillRect(0, 0, cv.width, cv.height);

    ctx.strokeStyle = '#d8e1ee';
    ctx.lineWidth = 1;
    for (let i = 0; i <= 4; i++) {
      const y = padT + (h * i) / 4;
      ctx.beginPath();
      ctx.moveTo(padL, y);
      ctx.lineTo(cv.width - padR, y);
      ctx.stroke();
    }

    const colors = ['#2d6cdf', '#ff8f1f', '#00a878'];
    const keys = ['protein', 'fat', 'carbohydrate'];
    const groupW = w / Math.max(1, rows.length);
    const barW = Math.max(5, Math.min(10, groupW * 0.2));
    const gap = 3;

    rows.forEach(function (r, i) {
      const gx = padL + i * groupW + groupW / 2;
      keys.forEach(function (k, s) {
        const v = Number(r[k]) || 0;
        const bh = (v / max) * h;
        const x = gx + (s - 1) * (barW + gap) - barW / 2;
        ctx.fillStyle = colors[s];
        ctx.fillRect(x, padT + h - bh, barW, bh);
      });
    });
  }

  function drawLineChart(host, rows, targetWeight, targetFat) {
    host.innerHTML = '';
    const cv = document.createElement('canvas');
    cv.width = host.clientWidth || 900;
    cv.height = host.clientHeight || 340;
    host.appendChild(cv);
    const ctx = cv.getContext('2d');

    const weightValues = rows
      .map(function (r) { return Number(r.weight); })
      .filter(function (v) { return Number.isFinite(v); });
    const fatValues = rows
      .map(function (r) { return Number(r.fatPercentage); })
      .filter(function (v) { return Number.isFinite(v); });

    const allWeightValues = weightValues.concat(Number.isFinite(Number(targetWeight)) ? [Number(targetWeight)] : []);
    const allFatValues = fatValues.concat(Number.isFinite(Number(targetFat)) ? [Number(targetFat)] : []);

    const weightMin = allWeightValues.length ? Math.min.apply(null, allWeightValues) : 0;
    const weightMax = allWeightValues.length ? Math.max.apply(null, allWeightValues) : 1;
    const fatMin = allFatValues.length ? Math.min.apply(null, allFatValues) : 0;
    const fatMax = allFatValues.length ? Math.max.apply(null, allFatValues) : 1;

    const padL = 52;
    const padR = 52;
    const padT = 22;
    const padB = 40;
    const w = cv.width - padL - padR;
    const h = cv.height - padT - padB;

    function paddedRange(min, max) {
      if (min === max) {
        return { min: min - 1, max: max + 1 };
      }
      const pad = Math.max(1, (max - min) * 0.15);
      return { min: Math.max(0, min - pad), max: max + pad };
    }

    const weightRange = paddedRange(weightMin, weightMax);
    const fatRange = paddedRange(fatMin, fatMax);

    function yFor(value, range) {
      const ratio = (value - range.min) / Math.max(0.0001, range.max - range.min);
      return padT + h - (ratio * h);
    }

    function xFor(index) {
      if (rows.length === 1) {
        return padL + w / 2;
      }
      return padL + (w * index) / (rows.length - 1);
    }

    function drawAxisTicks(range, x, align, color, suffix) {
      ctx.fillStyle = color;
      ctx.font = '11px "Noto Sans JP", sans-serif';
      ctx.textAlign = align;
      ctx.textBaseline = 'middle';
      for (let i = 0; i <= 4; i++) {
        const value = range.min + ((range.max - range.min) * (4 - i)) / 4;
        const y = padT + (h * i) / 4;
        ctx.fillText(value.toFixed(1) + suffix, x, y);
      }
    }

    function drawSeries(values, range, color) {
      const validPoints = values
        .map(function (value, index) {
          return Number.isFinite(value) ? { x: xFor(index), y: yFor(value, range) } : null;
        })
        .filter(Boolean);
      if (validPoints.length === 0) {
        return;
      }

      ctx.strokeStyle = color;
      ctx.lineWidth = 3;
      ctx.beginPath();
      validPoints.forEach(function (point, index) {
        if (index === 0) {
          ctx.moveTo(point.x, point.y);
        } else {
          ctx.lineTo(point.x, point.y);
        }
      });
      ctx.stroke();

      ctx.fillStyle = color;
      validPoints.forEach(function (point) {
        ctx.beginPath();
        ctx.arc(point.x, point.y, 4, 0, Math.PI * 2);
        ctx.fill();
      });
    }

    function drawTargetLine(value, range, color) {
      if (!Number.isFinite(Number(value))) {
        return;
      }
      const y = yFor(Number(value), range);
      ctx.save();
      ctx.setLineDash([6, 4]);
      ctx.strokeStyle = color;
      ctx.lineWidth = 2;
      ctx.beginPath();
      ctx.moveTo(padL, y);
      ctx.lineTo(cv.width - padR, y);
      ctx.stroke();
      ctx.restore();
    }

    ctx.clearRect(0, 0, cv.width, cv.height);
    ctx.fillStyle = '#ffffff';
    ctx.fillRect(0, 0, cv.width, cv.height);

    ctx.strokeStyle = '#d8e1ee';
    ctx.lineWidth = 1;
    for (let i = 0; i <= 4; i++) {
      const y = padT + (h * i) / 4;
      ctx.beginPath();
      ctx.moveTo(padL, y);
      ctx.lineTo(cv.width - padR, y);
      ctx.stroke();
    }

    ctx.strokeStyle = '#b7c4d6';
    ctx.beginPath();
    ctx.moveTo(padL, padT);
    ctx.lineTo(padL, cv.height - padB);
    ctx.lineTo(cv.width - padR, cv.height - padB);
    ctx.lineTo(cv.width - padR, padT);
    ctx.stroke();

    drawTargetLine(targetWeight, weightRange, '#2d6cdf');
    drawTargetLine(targetFat, fatRange, '#d7263d');
    drawSeries(rows.map(function (r) { return Number(r.weight); }), weightRange, '#2d6cdf');
    drawSeries(rows.map(function (r) { return Number(r.fatPercentage); }), fatRange, '#d7263d');

    drawAxisTicks(weightRange, padL - 8, 'right', '#2d6cdf', 'kg');
    drawAxisTicks(fatRange, cv.width - padR + 8, 'left', '#d7263d', '%');

    ctx.fillStyle = '#22364d';
    ctx.font = '11px "Noto Sans JP", sans-serif';
    ctx.textAlign = 'center';
    ctx.textBaseline = 'top';
    rows.forEach(function (row, index) {
      const label = String(row.date || '').slice(5);
      ctx.fillText(label, xFor(index), cv.height - padB + 8);
    });
  }

  function showEmpty(host, text) {
    host.innerHTML = '';
    const box = document.createElement('div');
    box.style.height = '100%';
    box.style.display = 'grid';
    box.style.placeItems = 'center';
    box.style.color = '#4e617a';
    box.style.fontWeight = '800';
    box.style.letterSpacing = '0.02em';
    box.textContent = text;
    host.appendChild(box);
  }

  function setRendererSize(renderer, host) {
    const w = host.clientWidth || 900;
    const h = host.clientHeight || 320;
    renderer.setSize(w, h);
    return { w, h };
  }

  function makeScene(host) {
    const scene = new THREE.Scene();
    scene.background = new THREE.Color(0xf6f9ff);

    const camera = new THREE.PerspectiveCamera(50, 1, 0.1, 1000);
    camera.position.set(7, 8, 12);
    camera.lookAt(0, 1.5, 0);

    const renderer = new THREE.WebGLRenderer({ antialias: true });
    renderer.setPixelRatio(Math.min(window.devicePixelRatio || 1, 2));
    host.innerHTML = '';
    host.appendChild(renderer.domElement);
    setRendererSize(renderer, host);

    const hemi = new THREE.HemisphereLight(0xffffff, 0x8899aa, 1.0);
    scene.add(hemi);

    const dir = new THREE.DirectionalLight(0xffffff, 0.8);
    dir.position.set(6, 10, 4);
    scene.add(dir);

    const grid = new THREE.GridHelper(16, 16, 0xc3d0e2, 0xe2e8f3);
    grid.position.y = 0;
    scene.add(grid);

    window.addEventListener('resize', function () {
      const size = setRendererSize(renderer, host);
      camera.aspect = size.w / size.h;
      camera.updateProjectionMatrix();
    });

    return { scene, camera, renderer };
  }

  function animate(renderer, scene, camera, tick) {
    function loop(t) {
      tick(t);
      renderer.render(scene, camera);
      requestAnimationFrame(loop);
    }
    requestAnimationFrame(loop);
  }

  function addBar(scene, x, z, h, color, options) {
    const opts = options || {};
    const height = Math.max(0.2, h);
    const width = opts.width || 0.95;
    const depth = opts.depth || 0.95;
    const opacity = opts.opacity == null ? 1 : opts.opacity;
    const geo = new THREE.BoxGeometry(width, height, depth);
    const mat = new THREE.MeshStandardMaterial({
      color,
      roughness: 0.45,
      metalness: 0.2,
      transparent: opacity < 1,
      opacity
    });
    const m = new THREE.Mesh(geo, mat);
    m.position.set(x, height / 2, z);
    scene.add(m);
    return m;
  }

  function addTargetPlate(scene, x, z, y, color) {
    const geo = new THREE.CylinderGeometry(0.48, 0.48, 0.04, 26);
    const mat = new THREE.MeshStandardMaterial({ color, transparent: true, opacity: 0.75 });
    const m = new THREE.Mesh(geo, mat);
    m.position.set(x, Math.max(0.04, y), z);
    scene.add(m);
    return m;
  }

  function normalize(val, max, scale) {
    return (Math.max(0, Number(val) || 0) / Math.max(1, max)) * scale;
  }

  function addScaleGuides(scene, host, yMax, drawScale, minX, maxX) {
    for (let i = 0; i <= 4; i++) {
      const value = Math.round((yMax * i) / 4);
      const y = (drawScale * i) / 4;
      const geo = new THREE.BufferGeometry().setFromPoints([
        new THREE.Vector3(minX, y, -0.55),
        new THREE.Vector3(maxX, y, -0.55)
      ]);
      const line = new THREE.Line(
        geo,
        new THREE.LineBasicMaterial({ color: i === 0 ? 0x96a6bf : 0xcfd8e6, transparent: true, opacity: 0.95 })
      );
      scene.add(line);

      const tick = document.createElement('div');
      tick.className = 'three-tick';
      tick.textContent = String(value);
      tick.style.bottom = (10 + ((host.clientHeight - 32) * i) / 4) + 'px';
      host.appendChild(tick);
    }
  }

  window.renderTopPfcGraph = function (hostId, actual, goal) {
    const host = document.getElementById(hostId);
    if (!host) return;
    const nutrients = [
      { key: 'protein', label: 'P', current: 0xc1121f, target: 0xf4a6ad, currentCss: '#c1121f', targetCss: '#f4a6ad' },
      { key: 'fat', label: 'F', current: 0x1e40af, target: 0x93c5fd, currentCss: '#1e40af', targetCss: '#93c5fd' },
      { key: 'carbohydrate', label: 'C', current: 0xca8a04, target: 0xfde68a, currentCss: '#ca8a04', targetCss: '#fde68a' }
    ];
    if (!window.THREE) {
      fallbackCompare(host, actual, goal, nutrients);
      return;
    }

    const max = Math.max(
      1,
      ...nutrients.map(function (n) {
        return Math.max(Number(actual[n.key]) || 0, Number(goal[n.key]) || 0);
      })
    );

    const base = makeScene(host);
    base.camera.position.set(6.8, 7.2, 11.2);
    const bars = [];
    const drawScale = 5.8;
    const minX = -3.6;
    const maxX = 3.6;
    addScaleGuides(base.scene, host, max, drawScale, minX, maxX);

    nutrients.forEach(function (n, i) {
      const x = i * 2.4 - 2.4;
      const currentH = normalize(actual[n.key], max, drawScale);
      const targetH = normalize(goal[n.key], max, drawScale);

      const currentBar = addBar(base.scene, x - 0.18, 0, currentH, n.current, { width: 0.34, depth: 0.52, opacity: 0.98 });
      const targetBar = addBar(base.scene, x + 0.18, 0, targetH, n.target, { width: 0.34, depth: 0.52, opacity: 0.72 });
      bars.push(currentBar, targetBar);

      addTargetPlate(base.scene, x - 0.18, 0, currentH, 0xffffff);
      addTargetPlate(base.scene, x + 0.18, 0, targetH, 0xffffff);

      const sprite = document.createElement('div');
      sprite.className = 'three-label';
      sprite.textContent = n.label + '  ' + (actual[n.key] || 0) + ' / ' + (goal[n.key] || 0);
      sprite.style.left = 50 + (x * 16) + '%';
      host.appendChild(sprite);
    });

    let phase = 0;
    animate(base.renderer, base.scene, base.camera, function () {
      phase += 0.01;
      base.camera.position.x = Math.sin(phase * 0.22) * 0.25 + 6.8;
      base.camera.lookAt(0, 1.8, 0);
      bars.forEach(function (b) {
        b.rotation.y += 0.0012;
      });
    });
  };

  window.renderPfcHistoryGraph = function (hostId, rows) {
    const host = document.getElementById(hostId);
    if (!host) return;
    if (!rows || rows.length === 0) {
      showEmpty(host, '履歴データがありません');
      return;
    }
    if (!window.THREE) {
      fallbackHistory(host, rows);
      return;
    }

    const base = makeScene(host);
    base.camera.position.set(6, 9, 13);
    base.camera.lookAt(0, 1.8, 0);

    const max = Math.max(
      1,
      ...rows.map(function (r) {
        return Math.max(Number(r.protein) || 0, Number(r.fat) || 0, Number(r.carbohydrate) || 0);
      })
    );

    const palette = [0x2d6cdf, 0xff8f1f, 0x00a878];
    const series = ['protein', 'fat', 'carbohydrate'];
    const bars = [];

    rows.forEach(function (r, day) {
      series.forEach(function (k, s) {
        const x = day * 1.2 - ((rows.length - 1) * 0.6);
        const z = s * 1.25 - 1.25;
        const h = normalize(r[k], max, 6.2);
        bars.push(addBar(base.scene, x, z, h, palette[s]));
      });
    });

    let t = 0;
    animate(base.renderer, base.scene, base.camera, function () {
      t += 0.01;
      base.camera.position.z = 12 + Math.sin(t * 0.7) * 0.8;
      base.camera.lookAt(0, 1.6, 0);
      for (var i = 0; i < bars.length; i++) {
        bars[i].rotation.y += 0.003;
      }
    });
  };

  window.renderHealthGraph = function (hostId, rows, targetWeight, targetFat) {
    const host = document.getElementById(hostId);
    if (!host) return;
    if (!rows || rows.length === 0) {
      showEmpty(host, '体重・体脂肪率データを入力するとグラフが表示されます');
      return;
    }
    drawLineChart(host, rows, targetWeight, targetFat);
  };
})();
