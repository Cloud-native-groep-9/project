describe('Register', () => {
    beforeEach(() => {
        cy.visit('http://localhost:3000/auth/register');
    })

    it('should successfully register a new user', () => {
        cy.get('input[type="text"]').type('Test User');
        cy.get('input[type="email"]').type('test@user.com');
        cy.get('input[type="password"]').eq(0).type('Test123');
        cy.get('input[type="password"]').eq(1).type('Test123');
        cy.get('button').contains('Create account').click();

        //should redirect to dashboard
        cy.url().should('include', '/dashboard');
        cy.contains('Total Balance').should('be.visible');
    })

    it('should give error when passwords do not match', () => {
        cy.get('input[type="text"]').type('Test User');
        cy.get('input[type="email"]').type('test@user2.com');
        cy.get('input[type="password"]').eq(0).type('Test123');
        cy.get('input[type="password"]').eq(1).type('Test1234');
        cy.get('button').contains('Create account').click();

        //should stay on register page
        cy.url().should('include', '/auth/register');
        cy.contains('Passwords do not match').should('be.visible');
    })

    it('should give invalid email when string is not an email', () => {
        cy.get('input[type="text"]').type('Test User');
        cy.get('input[type="email"]').type('demoexample.com');
        cy.get('input[type="password"]').eq(0).type('Test123');
        cy.get('input[type="password"]').eq(1).type('Test123');
        cy.get('button').contains('Create account').click();

        // Verify that we are still on the login page
        cy.url().should('include', '/auth/register');
    })
})