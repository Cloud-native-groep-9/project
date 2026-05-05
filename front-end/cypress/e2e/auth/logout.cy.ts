describe('Logout', () => {
    beforeEach(() => {
        cy.login('demo@example.com', 'demo123');
        cy.wait(6000);
    })

    it('should logout successfully', () => {
        cy.get('button[data-slot="button"]').contains('Demo').click();

        cy.contains('Logout').should('be.visible').click();
        cy.url().should('include', '/auth/login');
    })

})