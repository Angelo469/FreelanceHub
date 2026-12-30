package controller;

import javafx.animation.*;
import javafx.scene.*;
import javafx.scene.canvas.*;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.*;
import javafx.util.Duration;

public class Espaco {
    public static void aplicar(Scene scene) {
        Parent tela = scene.getRoot();
        Canvas c = new Canvas();
        c.setManaged(false);
        c.setMouseTransparent(true);
        StackPane p = new StackPane();
        p.setStyle("-fx-background-color: black;");
        scene.setRoot(p);
        p.getChildren().addAll(c, tela);
        c.widthProperty().bind(p.widthProperty());
        c.heightProperty().bind(p.heightProperty());

        double[][] r = new double[700][3];
        for (double[] v : r)
            for (int i = 0; i < 3; i++) v[i] = Math.random();

        new AnimationTimer() {
            public void handle(long agora) {
                if (scene.getWindow() == null) { stop(); return; }
                double t = agora / 1e9, w = c.getWidth(), h = c.getHeight();
                GraphicsContext g = c.getGraphicsContext2D();
                g.setGlobalAlpha(1);
                g.setFill(Color.BLACK);
                g.fillRect(0, 0, w, h);
                brilho(g, w * .2 + Math.sin(t * .2) * 60, h * .25, w * .5, "#3b2a7a");
                brilho(g, w * .85, h * .7 + Math.cos(t * .15) * 50, w * .4, "#4a1f2c");

                g.setFill(Color.WHITE);
                for (int i = 0; i < 250; i++) {
                    g.setGlobalAlpha(.35 + .35 * Math.sin(t * 2 + i));
                    double s = r[i][2] * 2;
                    g.fillOval((r[i][0] * w + t * s * 4) % w, r[i][1] * h, s, s);
                }

                double f = (t % 6) / 1.2;
                if (f < 1) {
                    double x = w * (.9 - f * .6), y = h * (.05 + f * .3);
                    g.setGlobalAlpha(1 - f);
                    g.setStroke(Color.web("#dfe6ff"));
                    g.strokeLine(x, y, x + 90, y - 45);
                }
            }
        }.start();

        FadeTransition surgir = new FadeTransition(Duration.seconds(1.2), tela);
        surgir.setFromValue(0);
        surgir.setToValue(1);
        TranslateTransition subir = new TranslateTransition(Duration.seconds(1.2), tela);
        subir.setFromY(40);
        subir.setToY(0);
        new ParallelTransition(surgir, subir).play();
    }

    private static void brilho(GraphicsContext g, double x, double y, double raio, String cor) {
        g.setGlobalAlpha(.6);
        g.setFill(new RadialGradient(0, 0, x, y, raio, false, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web(cor)), new Stop(1, Color.TRANSPARENT)));
        g.fillOval(x - raio, y - raio, raio * 2, raio * 2);
    }

    private static void disco(GraphicsContext g, double[][] r, double t,
                              double cx, double cy, double R, boolean frente) {
        for (double[] v : r) {
            double d = R * (1.35 + v[0] * 2.4);
            double a = v[1] * 6.283 + t * 2.2 / (1 + v[0] * 3);
            if ((Math.sin(a) > 0) != frente) continue;
            g.setGlobalAlpha(1 - v[0] * .7);
            g.setFill(Color.web(v[0] < .25 ? "#fff1dc" : v[0] < .6 ? "#ff9a55" : "#a996ff"));
            g.fillOval(cx + Math.cos(a) * d, cy + Math.sin(a) * d * .22, 1 + v[2] * 2, 1 + v[2] * 2);
        }
    }
}