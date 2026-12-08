(function () {
    'use strict';

    const form = document.getElementById('point-form');
    const canvasForm = document.getElementById('canvas-form');
    const xInput = document.getElementById('x-input');
    const yBoxes = form.querySelectorAll('input[name="y"]');
    const rInput = document.getElementById('r-input');
    const xError = document.getElementById('x-error');
    const yError = document.getElementById('y-error');
    const rError = document.getElementById('r-error');
    const canvasError = document.getElementById('canvas-error');
    const canvas = document.getElementById('plane');

    const ALLOWED_Y = ['-4', '-3', '-2', '-1', '0', '1', '2', '3', '4'];
    const NUMBER = /^-?\d{1,10}(\.\d{1,20})?$/;

    const graph = Graph.create(canvas);
    const points = Graph.readPoints('#results-body tr[data-x]');

    function normalize(raw) {
        return raw.trim().replace(',', '.');
    }

    function compareToInt(raw, n) {
        const negative = raw.charAt(0) === '-';
        const parts = raw.replace('-', '').split('.');
        const intPart = Number(parts[0]);
        const hasFraction = parts.length > 1 && /[1-9]/.test(parts[1]);
        const target = negative ? -n : n;
        const c = intPart > target ? 1 : intPart < target ? -1 : (hasFraction ? 1 : 0);
        return negative ? -c : c;
    }

    function inOpenRange(raw, min, max) {
        return NUMBER.test(raw) && compareToInt(raw, min) > 0 && compareToInt(raw, max) < 0;
    }

    function checkedValues(inputs) {
        return Array.prototype.filter.call(inputs, function (i) { return i.checked; })
            .map(function (i) { return i.value; });
    }

    function selectedR() {
        const raw = normalize(rInput.value);
        return inOpenRange(raw, 2, 5) ? raw : null;
    }

    function redraw() {
        const r = selectedR();
        graph.draw(r ? Number(r) : null, points);
    }

    function validateText(input, error, min, max, name) {
        const raw = normalize(input.value);
        input.classList.remove('invalid');
        error.textContent = '';
        if (raw === '') {
            error.textContent = 'Введите ' + name;
        } else if (!inOpenRange(raw, min, max)) {
            error.textContent = name + ' должен быть числом в интервале (' + min + '; ' + max + ')';
        } else {
            return true;
        }
        input.classList.add('invalid');
        return false;
    }

    function validateForm() {
        let valid = validateText(xInput, xError, -5, 3, 'X');

        yError.textContent = '';
        const ys = checkedValues(yBoxes);
        if (ys.length !== 1 || !ALLOWED_Y.includes(ys[0])) {
            yError.textContent = 'Выберите значение Y';
            valid = false;
        }

        if (!validateText(rInput, rError, 2, 5, 'R')) {
            valid = false;
        }

        return valid;
    }

    function sanitize(input) {
        let v = input.value.replace(/[^0-9,.\-]/g, '');
        v = v.replace(/(?!^)-/g, '');
        const parts = v.split(/[.,]/);
        if (parts.length > 2) {
            v = parts[0] + '.' + parts.slice(1).join('');
        }
        input.value = v;
    }

    xInput.addEventListener('input', function () {
        sanitize(xInput);
    });

    rInput.addEventListener('input', function () {
        sanitize(rInput);
        rError.textContent = '';
        rInput.classList.remove('invalid');
        canvasError.textContent = '';
        redraw();
    });

    form.addEventListener('submit', function (e) {
        if (!validateForm()) {
            e.preventDefault();
            return;
        }
        xInput.value = normalize(xInput.value);
        rInput.value = normalize(rInput.value);
    });

    yBoxes.forEach(function (box) {
        box.addEventListener('change', function () {
            if (box.checked) {
                yBoxes.forEach(function (other) {
                    if (other !== box) other.checked = false;
                });
            }
            yError.textContent = '';
        });
    });

    canvas.addEventListener('click', function (e) {
        canvasError.textContent = '';
        const r = selectedR();
        if (r === null) {
            canvasError.textContent = 'Невозможно определить координаты точки: задайте радиус R в интервале (2; 5)';
            return;
        }

        const c = graph.toCoords(e);
        const x = Math.round(c.x * 1000) / 1000;
        const y = Math.round(c.y * 1000) / 1000;

        if (x <= -5 || x >= 3) {
            canvasError.textContent = 'X = ' + x + ' не входит в (-5; 3)';
            return;
        }
        if (y < -4 || y > 4) {
            canvasError.textContent = 'Y = ' + y + ' не входит в [-4; 4]';
            return;
        }

        canvasForm.elements.x.value = String(x);
        canvasForm.elements.y.value = String(y);
        canvasForm.elements.r.value = r;
        canvasForm.submit();
    });

    redraw();
})();