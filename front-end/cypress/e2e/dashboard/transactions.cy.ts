describe('Transactions', () => {
    beforeEach(() => {
        cy.login('demo@example.com', 'demo123');
        cy.get('button').contains('Transactions').click();
    })

    it('should display the transactions', () => {

        cy.get('h1').should('contain', 'Transactions');
    })

    it('should create a new transaction', () => {
        cy.get('button').contains('Add Transaction').click();
        cy.contains('label', 'Income').click();
        cy.get('input[type="number"]').type('500');
        cy.get('input[type="text"]').type('Salary');
        cy.get('select').eq(0).select('SALARY');
        cy.get('select').eq(1).select('Shared Wallet');
        cy.get('button').contains('Add Transaction').click();

        // Check if the new wallet is displayed in the list
        cy.contains('Salary').should('be.visible');
    })

    it('should give description required error', () => {
        cy.get('button').contains('Add Transaction').click();
        cy.get('button').contains('Add Transaction').click();
        cy.contains('Description is required').should('be.visible');
    })
    it('should give amount required error', () => {
        cy.get('button').contains('Add Transaction').click();
        cy.get('input[type="text"]').type('Test Transaction');
        cy.get('button').contains('Add Transaction').click();
        cy.contains('Please enter a valid amount').should('be.visible');
    });

})