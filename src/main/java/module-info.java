module Game {
    requires javafx.controls;
    requires javafx.media;
    requires com.google.gson;
    requires org.jsoup;
    requires org.slf4j;
    requires ch.qos.logback.classic;

    exports org.example;


    opens org.example.Dialogue to com.google.gson;
    opens org.example.Inventory to com.google.gson;
    opens org.example.States to com.google.gson;
    opens org.example.Trial to com.google.gson;
    opens org.example.Trial.Loader to com.google.gson;
    opens org.example.Map.Loader.Data to com.google.gson;
    opens org.example.World to com.google.gson;
}
