package org.labpro.ctf;

import javafx.application.Application;
import org.labpro.ctf.gui.MainApp;

public class Main {
    public static void main(String[] args) {
        System.out.println("Assalamualaikum Dunya");
        try {
            Application.launch(MainApp.class, args);
        } catch (Exception e) {
            System.out.println(e.toString());
        }
    }
}
