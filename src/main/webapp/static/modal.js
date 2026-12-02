(function () {
    'use strict';

    const modal = document.getElementById('confirm-modal');
    const openButton = document.getElementById('clear-button');
    const cancelButton = document.getElementById('cancel-button');

    function open() {
        modal.hidden = false;
        cancelButton.focus();
    }

    function close() {
        modal.hidden = true;
        openButton.focus();
    }

    openButton.addEventListener('click', open);
    cancelButton.addEventListener('click', close);

    modal.addEventListener('click', function (e) {
        if (e.target === modal) close();
    });

    document.addEventListener('keydown', function (e) {
        if (e.key === 'Escape' && !modal.hidden) close();
    });
})();
