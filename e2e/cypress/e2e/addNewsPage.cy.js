context('add NewsPage', () => {
    let msgText = 'msg' + new Date().getTime();

    it('create Newspage', () => {
        cy.loginAdmin();
        cy.createNewsPage(msgText);
    })

});
