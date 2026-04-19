module systemlindenmeyer {
    requires javafx.controls;
    requires javafx.fxml;

    opens systemlindenmeyer.view.affichage to javafx.fxml;
    exports systemlindenmeyer.view.affichage;
    exports systemlindenmeyer.view.tortue;
    exports systemlindenmeyer.controller;
    exports systemlindenmeyer.model;
    exports systemlindenmeyer.model.symbole;
    exports systemlindenmeyer.model.regle;
}


