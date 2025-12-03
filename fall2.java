package com.example.fall2;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class fall2 extends Application {

    private int score = 0;
    private int lives = 5;
    private final int maxLives = 5;
    private boolean gameOver = false;

    private ImageView activeItem;

    private boolean mouseControlActive = false;
    private long controlEffectEndTime = 0;
    private long controlCooldownEndTime = 0;

    @Override
    public void start(Stage stage) {
        showMenu(stage);
    }

    private void showMenu(Stage stage) {
        VBox menu = new VBox(20);
        menu.setStyle("-fx-alignment: center; -fx-background-color: white;");
        menu.setPrefSize(750, 750);

        Label title = new Label("noname");
        title.setStyle("-fx-font-size: 40px; -fx-text-fill: blue;");
        menu.getChildren().add(title);

        Button startBtn = new Button("Start Game");
        startBtn.setStyle("-fx-font-size: 30px; -fx-padding: 10 30;");
        startBtn.setOnAction(e -> startGame(stage));

        Button exitBtn = new Button("Exit");
        exitBtn.setStyle("-fx-font-size: 25px; -fx-padding: 10 30;");
        exitBtn.setOnAction(e -> stage.close());

        menu.getChildren().addAll(startBtn, exitBtn);

        stage.setScene(new Scene(menu, 750, 750));
        stage.setTitle("MENU");
        stage.show();
    }

    private void startGame(Stage stage) {

        score = 0;
        lives = 5;
        gameOver = false;

        Pane root = new Pane();
        Scene scene = new Scene(root, 750, 750);

        Image backgroundImage = new Image(getClass().getResource("/white.jpeg").toString());
        ImageView backgroundView = new ImageView(backgroundImage);
        backgroundView.setFitWidth(750);
        backgroundView.setFitHeight(750);

        ImageView player = new ImageView(new Image(getClass().getResource("/dogi.jpg").toString()));
        player.setFitWidth(80);
        player.setFitHeight(80);
        player.setLayoutX(300);
        player.setLayoutY(670);

        ImageView normalItem = new ImageView(new Image(getClass().getResource("/justbone.png").toString()));
        normalItem.setFitWidth(45);
        normalItem.setFitHeight(45);

        ImageView dangerousItem = new ImageView(new Image(getClass().getResource("/collar.jpg").toString()));
        dangerousItem.setFitWidth(45);
        dangerousItem.setFitHeight(45);
        dangerousItem.setVisible(false);

        ImageView rareItem = new ImageView(new Image(getClass().getResource("/bluebone.png").toString()));
        rareItem.setFitWidth(50);
        rareItem.setFitHeight(50);
        rareItem.setVisible(false);

        ImageView controlItem = new ImageView(new Image(getClass().getResource("/cursor.png").toString()));
        controlItem.setFitWidth(50);
        controlItem.setFitHeight(50);
        controlItem.setVisible(false);

        Label scoreLabel = new Label("Score: 0");
        scoreLabel.setStyle("-fx-font-size: 20px; -fx-text-fill: gray;");
        scoreLabel.setLayoutX(10);
        scoreLabel.setLayoutY(10);

        Label livesLabel = new Label("Lives: " + lives);
        livesLabel.setStyle("-fx-font-size: 20px; -fx-text-fill: blue;");
        livesLabel.setLayoutX(10);
        livesLabel.setLayoutY(40);

        root.getChildren().addAll(backgroundView, player, normalItem, dangerousItem, rareItem, controlItem, scoreLabel, livesLabel);

        chooseNextItem(normalItem, dangerousItem, rareItem, controlItem);

        scene.setOnMouseMoved(event -> {
            if (mouseControlActive && !gameOver) {
                player.setLayoutX(event.getX() - player.getFitWidth() / 2);
            }
        });

        AnimationTimer gameLoop = new AnimationTimer() {
            double speed = 2;

            @Override
            public void handle(long now) {

                if (gameOver) return;

                if (mouseControlActive && System.currentTimeMillis() > controlEffectEndTime) {
                    mouseControlActive = false;
                }

                activeItem.setLayoutY(activeItem.getLayoutY() + speed);

                if (activeItem.getLayoutY() > 750) {

                    if (activeItem == normalItem) {
                        lives--;
                        livesLabel.setText("Lives: " + lives);
                    }

                    if (lives <= 0) {
                        endGame(livesLabel);
                        return;
                    }

                    chooseNextItem(normalItem, dangerousItem, rareItem, controlItem);
                }

                if (activeItem.getBoundsInParent().intersects(player.getBoundsInParent()) &&
                        activeItem.getLayoutY() > 600) {

                    if (activeItem == dangerousItem) {
                        lives = 0;
                        endGame(livesLabel);
                        return;
                    }

                    if (activeItem == rareItem) {
                        lives = maxLives;
                        livesLabel.setText("Lives: " + lives);

                    } else if (activeItem == controlItem) {

                        mouseControlActive = true;

                        controlEffectEndTime = System.currentTimeMillis() + 15000; // 15 sec
                        controlCooldownEndTime = System.currentTimeMillis() + 25000; // 25 sec

                    } else {
                        score++;
                        scoreLabel.setText("Score: " + score);
                        speed += 0.05;
                    }

                    chooseNextItem(normalItem, dangerousItem, rareItem, controlItem);
                }
            }
        };

        scene.setOnKeyPressed(event -> {

            if (event.getCode() == KeyCode.ESCAPE) {
                gameLoop.stop();
                showMenu(stage);
                return;
            }

            if (!gameOver && !mouseControlActive) {
                if (event.getCode() == KeyCode.A && player.getLayoutX() > 0) {
                    player.setLayoutX(player.getLayoutX() - player.getFitWidth());
                }
                if (event.getCode() == KeyCode.D && player.getLayoutX() < scene.getWidth() - player.getFitWidth()) {
                    player.setLayoutX(player.getLayoutX() + player.getFitWidth());
                }
            }
        });

        gameLoop.start();
        stage.setScene(scene);
        stage.setTitle("Falling Game");
        stage.show();
    }

    private void endGame(Label label) {
        gameOver = true;
        label.setStyle("-fx-font-size: 30px; -fx-text-fill: black;");
        label.setText("GAME OVER!");
    }

    private void resetItem(ImageView item) {
        item.setLayoutX(Math.random() * 700);
        item.setLayoutY(0);
    }

    private void chooseNextItem(ImageView normal, ImageView danger, ImageView rare, ImageView control) {

        double randomValue = Math.random();

        if (randomValue < 0.10) {
            activeItem = danger;
            danger.setVisible(true);
            rare.setVisible(false);
            control.setVisible(false);
            normal.setVisible(false);
            resetItem(danger);

        } else if (randomValue < 0.15) {
            activeItem = rare;
            rare.setVisible(true);
            danger.setVisible(false);
            control.setVisible(false);
            normal.setVisible(false);
            resetItem(rare);

        } else if (randomValue < 0.30 && System.currentTimeMillis() > controlCooldownEndTime) {
            activeItem = control;
            control.setVisible(true);
            rare.setVisible(false);
            danger.setVisible(false);
            normal.setVisible(false);
            resetItem(control);

        } else {
            activeItem = normal;
            normal.setVisible(true);
            danger.setVisible(false);
            rare.setVisible(false);
            control.setVisible(false);
            resetItem(normal);
        }
    }

    public static void main(String[] args) {
        launch();
    }
}
