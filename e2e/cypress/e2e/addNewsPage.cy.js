context('add NewsPage', () => {
    let msgText = 'msg' + new Date().getTime();

    it('create NewsPage', () => {
        cy.loginAdmin();
        cy.createNewsPage(msgText);
    })

});
