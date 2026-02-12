module systemlindenmeyer {
    requires javafx.controls;
    requires javafx.fxml;

    opens systemlindenmeyer.view.affichage to javafx.fxml;
    exports systemlindenmeyer.view.affichage;
}


