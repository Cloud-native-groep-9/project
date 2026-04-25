describe('Wallet', () => {
    beforeEach(() => {
        cy.login('demo@example.com', 'demo123');
        cy.get('button').contains('Wallets').click();
    })

    it('should display the wallets', () => {

        cy.get('h1').should('contain', 'My Wallets');
    })
/*
    it('should create a new wallet', () => {
        cy.get('button').contains('Create Wallet').click();
        cy.get('input[type="text"]').type('Test Wallet');
        cy.get('input[type="number"]').eq(0).type('1000');
        cy.get('input[type="number"]').eq(1).type('250');
        cy.get('button').contains('Create').click();

        // Check if the new wallet is displayed in the list
        cy.contains('Test Wallet').should('be.visible');
    })
*/
    it('should give name required error', () => {
        cy.get('button').contains('Create Wallet').click();
        cy.get('button').contains('Create Wallet').click();
        cy.contains('Wallet name is required').should('be.visible');
    })
    it('should give budget required error', () => {
        cy.get('button').contains('Create Wallet').click();
        cy.get('input[type="text"]').type('Test Wallet');
        cy.get('button').contains('Create Wallet').click();
        cy.contains('Please enter a valid budget amount').should('be.visible');
    })
    it('should give balance required error', () => {
        cy.get('button').contains('Create Wallet').click();
        cy.get('input[type="text"]').type('Test Wallet');
        cy.get('input[type="number"]').eq(1).type('1000');
        cy.get('button').contains('Create Wallet').click();
        cy.contains('Please enter a valid start balance').should('be.visible');
    })

})