package ru.guu;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;

public class App extends Application {
    private static final int WIDTH = 800;
    private static final int HEIGHT = 600;

    private Game game;
    private Label scoreLabel;
    private Label collisionsLabel;
    private Pane gamePane;

    @Override
    public void start(Stage stage) {
        gamePane = new Pane();
        gamePane.setPrefSize(WIDTH, HEIGHT);
        gamePane.setStyle("-fx-background-color: #f4f7fb;");

        game = new Game(WIDTH, HEIGHT);
        gamePane.getChildren().addAll(game.getObstacles());
        gamePane.getChildren().add(game.getPlayer());

        scoreLabel = new Label();
        scoreLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        collisionsLabel = new Label();
        collisionsLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        Button restartButton = new Button("Начать заново");
        restartButton.setStyle("-fx-font-size: 14px; -fx-padding: 8 14 8 14;");
        restartButton.setOnAction(event -> {
            game.resetRound();
            updateLabels();
            gamePane.requestFocus();
        });

        Label instructions = new Label("Управление: стрелки на клавиатуре. Избегайте красных препятствий.");
        instructions.setStyle("-fx-font-size: 14px;");

        VBox info = new VBox(8, scoreLabel, collisionsLabel, restartButton, instructions);
        info.setLayoutX(12);
        info.setLayoutY(12);
        info.setStyle("-fx-background-color: white; -fx-padding: 12; -fx-background-radius: 8;");

        gamePane.getChildren().add(info);
        Scene scene = new Scene(gamePane, WIDTH, HEIGHT);
        scene.setOnKeyPressed(event -> {
            switch (event.getCode()) {
                case UP, DOWN, LEFT, RIGHT -> {
                    game.handleKeyPress(event.getCode());
                    updateLabels();
                }
                default -> { }
            }
        });

        updateLabels();
        stage.setTitle("ЛЗ15 — JavaFX игра");
        stage.setScene(scene);
        stage.show();
        gamePane.requestFocus();
    }

    private void updateLabels() {
        scoreLabel.setText("Счёт партии: " + game.getScore());
        collisionsLabel.setText("Столкновения за сеанс: " + game.getCollisionCount());
    }

    public static void main(String[] args) {
        launch(args);
    }
}
