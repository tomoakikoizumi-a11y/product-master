// 二重送信防止: data-once を付けたボタンは押下後に無効化する
document.querySelectorAll('form').forEach(form => {
    form.addEventListener('submit', e => {
        const btn = e.submitter;
        if (btn && btn.hasAttribute('data-once')) {
            // 無効化すると name/value が送られないため、少し遅らせて無効化する
            setTimeout(() => { btn.disabled = true; btn.textContent = '処理中...'; }, 0);
        }
    });
});

// 文字数カウンター
document.querySelectorAll('[data-counter]').forEach(el => {
    const counter = document.getElementById(el.dataset.counter);
    const update = () => { counter.textContent = el.value.length; };
    el.addEventListener('input', update);
    update();
});
