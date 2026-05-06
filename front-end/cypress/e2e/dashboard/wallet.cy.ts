describe('Wallet', () => {
    beforeEach(() => {
        cy.login('demo@example.com', 'demo123');
        cy.get('button').contains('Wallets').click();
    })

    it('should display the wallets', () => {

        cy.get('h1').should('contain', 'My Wallets');
    })

    it('should create a new wallet', () => {
        cy.get('button').contains('Create Wallet').click();
        cy.get('input[type="text"]').type('Test Wallet');
        cy.get('input[type="number"]').eq(0).type('1000');
        cy.get('input[type="number"]').eq(1).type('250');
        cy.get('button').contains('Create').click();

        // Check if the new wallet is displayed in the list
        cy.contains('Test Wallet').should('be.visible');
    })

    it('should give name required error', () => {
        cy.get('button').contains('Create Wallet').click();
        cy.wait(2000);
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

    it('should invite a new user to the wallet by email', () => {
        cy.get('button').contains('Create Wallet').click();
        cy.get('input[type="text"]').type('kkk');
        cy.get('input[type="number"]').eq(0).type('1000');
        cy.get('input[type="number"]').eq(1).type('250');
        cy.get('button').contains('Create').click();

        // Check if the new wallet is displayed in the list
        cy.wait(2000);
        cy.contains('[data-slot="card"]', 'kkk').contains('button', 'View Details').click();

        // Click on the invite button
        cy.get('button').contains('Invite User').click();

        // Type in the email of the user to invite
        cy.get('input[type="email"]').type('test@user.com');
        cy.get('button').contains('Send invite').click();

        cy.get('button[data-slot="button"]').contains('Demo').click();

        cy.contains('Logout').should('be.visible').click();
        cy.url().should('include', '/auth/login');

        cy.login('test@user.com', 'Test123');
        cy.wait(2000);

        cy.get('button').contains('Pending invites').click();
        cy.contains('demo@example.com').should('be.visible');
        cy.contains('Accept').click();
        cy.contains('Confirm').click();
    })

    it('should leave a shared wallet', () => {
        cy.get('button[data-slot="button"]').contains('Demo').click();

        cy.contains('Logout').should('be.visible').click();
        cy.url().should('include', '/auth/login');
        cy.login('test@user.com', 'Test123');
        cy.wait(2000);
        cy.get('button').contains('Wallets').click();
        cy.contains('[data-slot="card"]', 'kkk').contains('button', 'View Details').click();
        cy.get('button').contains('Leave Wallet').click();
        cy.contains('This action cannot be undone. You will lose access to this wallet.').should('be.visible');
        cy.wait(1000);
        cy.contains('[data-slot="alert-dialog-content"]', 'Leave wallet?').contains('button', 'Leave').click();
        cy.contains('Left wallet successfully').should('be.visible');
    })

    it('should kick a user from the wallet', () => {
        cy.contains('[data-slot="card"]', 'rrr').contains('button', 'View Details').click();
        cy.get('button').contains('Show wallet users').click();
        cy.contains('[data-slot="dropdown-menu-item"]', 'test@user.com').contains('button', 'KICK').click();
        cy.get('button').contains('Remove').click();
        cy.contains('test@user.com removed').should('be.visible');
    })

})