describe('Finance app', () => {
    it('Load the login page succesful', () => {
        cy.visit('/auth/login');
        cy.get('strong').should('contain', 'Demo credentials:');
    });
});