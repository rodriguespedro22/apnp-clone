// Requisito 3 (Front-end III): classe com métodos.
export class Usuario {
    constructor(dto = {}) {
        Object.assign(this, dto);
    }

    nomeCompleto() {
        return [this.nome, this.sobrenome].filter(Boolean).join(' ');
    }

    iniciais() {
        return [this.nome, this.sobrenome].filter(Boolean).map((p) => p.trim()[0].toUpperCase()).join('');
    }

    ehAdmin() {
        return this.papelGlobal === 'ADMIN';
    }
}
