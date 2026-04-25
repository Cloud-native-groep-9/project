declare global {
    namespace Cypress {
        interface Chainable {
            /**
             * Custom command om in te loggen
             * @example cy.login('email', 'password')
             */
            login(email: string, password: string): Chainable<void>;
        }
    }
}
export{};

Cypress.Commands.add('login', (username: string, password: string) => {
    cy.visit('http://localhost:3000/auth/login');
    cy.get('input[type="email"]').type(username);
    cy.get('input[type="password"]').type(password);
    cy.get('button').contains('Sign in').click();
});