// Requisito 4: componente que cria/remove a classe e o listener de fechar.
export class Dropdown {
    static #aberto = null;

    constructor(botao, menu) {
        this.botao = botao;
        this.menu = menu;
        this.fecharFora = (e) => {
            if (!this.menu.contains(e.target) && !this.botao.contains(e.target)) this.fechar();
        };
        this.fecharEsc = (e) => { if (e.key === 'Escape') { this.fechar(); this.botao.focus(); } };
        botao.setAttribute('aria-expanded', 'false');
        botao.addEventListener('click', (e) => { e.preventDefault(); this.alternar(); });
    }

    abrir() {
        if (Dropdown.#aberto && Dropdown.#aberto !== this) Dropdown.#aberto.fechar();
        this.menu.classList.add('show');
        this.botao.classList.add('show');
        this.botao.setAttribute('aria-expanded', 'true');
        document.addEventListener('click', this.fecharFora);
        document.addEventListener('keydown', this.fecharEsc);
        Dropdown.#aberto = this;
    }

    fechar() {
        this.menu.classList.remove('show');
        this.botao.classList.remove('show');
        this.botao.setAttribute('aria-expanded', 'false');
        document.removeEventListener('click', this.fecharFora);
        document.removeEventListener('keydown', this.fecharEsc);
        if (Dropdown.#aberto === this) Dropdown.#aberto = null;
    }

    alternar() {
        this.menu.classList.contains('show') ? this.fechar() : this.abrir();
    }
}
