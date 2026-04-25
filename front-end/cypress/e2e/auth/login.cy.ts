describe('Login', () => {
    beforeEach(() => {
        cy.visit('http://localhost:3000/auth/login');
    })

    it('should successfully log in with demo credentials', () => {
        cy.get('input[type="email"]').type('demo@example.com');
        cy.get('input[type="password"]').type('demo123');
        cy.get('button').contains('Sign in').click();

        //Check Toast
        cy.contains('Login successful!').should('be.visible');

        // Verify that we are redirected to the dashboard
        cy.url().should('include', '/dashboard');
        cy.contains('Total Balance').should('be.visible');
    });

    it('should give error with invalid credentials', () => {
        cy.get('input[type="email"]').type('demo@example.com');
        cy.get('input[type="password"]').type('zeehond');
        cy.get('button').contains('Sign in').click();

        // Verify that we are still on the login page
        cy.url().should('include', '/auth/login');

        //Fixen naar Login failed?
        //cy.contains('Login failed').should('be.visible');
        cy.contains('Unknown error').should('be.visible');
    })

    it('should give error with empty fields', () => {
        // No field filled in
        cy.get('button').contains('Sign in').click();

        // Verify that we are still on the login page
        cy.url().should('include', '/auth/login');
        cy.contains('Please fill in all fields').should('be.visible');
    })

    it('should give an error with 1 field filled in', () => {
        cy.get('input[type="email"]').type('demo@example.com');
        cy.get('button').contains('Sign in').click();

        // Verify that we are still on the login page
        cy.url().should('include', '/auth/login');
        cy.contains('Please fill in all fields').should('be.visible');
    })

    it('should give invalid email when string is not an email', () => {
        cy.get('input[type="email"]').type('demoexample.com');
        cy.get('button').contains('Sign in').click();

        // Verify that we are still on the login page
        cy.url().should('include', '/auth/login');
    })
})