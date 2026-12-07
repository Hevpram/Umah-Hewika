module com.umahhewika {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires java.prefs;
    requires java.desktop;

    opens com.umahhewika to javafx.fxml;
    opens com.umahhewika.controller to javafx.fxml;

    /* OPEN STATEMENT */
    // OPEN MODEL
    opens com.umahhewika.model.pengguna to javafx.base;
    opens com.umahhewika.model.pengguna.enums to javafx.base;
    opens com.umahhewika.model.kamar to javafx.base;
    opens com.umahhewika.model.kamar.enums to javafx.base;
    opens com.umahhewika.model.reservasi to javafx.base;
    opens com.umahhewika.model.reservasi.enums to javafx.base;
    opens com.umahhewika.model.member to javafx.base;
    opens com.umahhewika.model.member.enums to javafx.base;

    /* EXPORT STATEMENT */
    // EXPORT CORE & EXCEPTION
    exports com.umahhewika;
    exports com.umahhewika.util;
    exports com.umahhewika.exception;

    // EXPORT MODEL
    exports com.umahhewika.model.pengguna;
    exports com.umahhewika.model.pengguna.kontrak;
    exports com.umahhewika.model.pengguna.enums;
    exports com.umahhewika.model.kamar;
    exports com.umahhewika.model.kamar.enums;
    exports com.umahhewika.model.reservasi;
    exports com.umahhewika.model.reservasi.enums;
    exports com.umahhewika.model.member;
    exports com.umahhewika.model.member.enums;

    // EXPORT DAO
    exports com.umahhewika.dao.pengguna;
    exports com.umahhewika.dao.kamar;
    exports com.umahhewika.dao.reservasi;
    exports com.umahhewika.dao.member;

    // EXPORT SERVICE
    exports com.umahhewika.service;
    exports com.umahhewika.service.kontrak;

    opens com.umahhewika.controller.auth to javafx.fxml;
    opens com.umahhewika.controller.owner to javafx.fxml;
    opens com.umahhewika.controller.resepsionis to javafx.fxml;
    opens com.umahhewika.controller.tamu to javafx.fxml;
    opens com.umahhewika.controller.housekeeping to javafx.fxml;
    
}