describe('Logout', () => {
    beforeEach(() => {
        cy.login('demo@example.com', 'demo123');
        cy.wait(5000);
    })

    it('should logout successfully', () => {
        cy.contains('Demo').click();

        cy.contains('Logout').should('be.visible').click();
        cy.url().should('include', '/auth/login');
    })

})