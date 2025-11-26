package com.example.fall2;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

public class fall2 extends Application {

    private int score = 0;
    private int lives = 5;
    private boolean gameOver = false;

    private ImageView activeItem;

    @Override
    public void start(Stage stage) {

        Pane root = new Pane();
        Scene scene = new Scene(root, 750, 750);


        Image backgroundImage = new Image(getClass().getResource("/pole.jpg").toString());
        ImageView backgroundView = new ImageView(backgroundImage);
        backgroundView.setFitWidth(750);    //750
        backgroundView.setFitHeight(750);   //750


        ImageView player = new ImageView(new Image(getClass().getResource("/dog.jpg").toString()));
        player.setFitWidth(80);  //80
        player.setFitHeight(50); //50
        player.setLayoutX(300); //300
        player.setLayoutY(680); //680


        ImageView normalItem = new ImageView(new Image(getClass().getResource("/justbone.png").toString()));
        normalItem.setFitWidth(45);  //45
        normalItem.setFitHeight(45); //45


        ImageView dangerousItem = new ImageView(new Image(getClass().getResource("/collar.jpg").toString()));
        dangerousItem.setFitWidth(45);  //45
        dangerousItem.setFitHeight(45); //45
        dangerousItem.setVisible(false);


        Label scoreLabel = new Label("Score: 0");
        scoreLabel.setStyle("-fx-font-size: 20px; -fx-text-fill: red;");
        scoreLabel.setLayoutX(10);  //10
        scoreLabel.setLayoutY(10);  //10


        Label livesLabel = new Label("Lives: " + lives);
        livesLabel.setStyle("-fx-font-size: 20px; -fx-text-fill: blue;");
        livesLabel.setLayoutX(10);   //10
        livesLabel.setLayoutY(40);   //40


        root.getChildren().addAll(backgroundView, player, normalItem, dangerousItem, scoreLabel, livesLabel);

        chooseNextItem(normalItem, dangerousItem);

        scene.setOnKeyPressed(event -> {
            if (!gameOver) {
                if (event.getCode() == KeyCode.A && player.getLayoutX() > 0) {
                    player.setLayoutX(player.getLayoutX() - player.getFitWidth());
                }
                if (event.getCode() == KeyCode.D && player.getLayoutX() < scene.getWidth() - player.getFitWidth()) {
                    player.setLayoutX(player.getLayoutX() + player.getFitWidth());
                }
            }
        });

        new AnimationTimer() {
            double speed = 2;

            @Override
            public void handle(long now) {

                if (gameOver) return;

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

                    chooseNextItem(normalItem, dangerousItem);
                }


                if (activeItem.getBoundsInParent().intersects(player.getBoundsInParent()) && activeItem.getLayoutY() > 600) {

                    if (activeItem == dangerousItem) {
                        lives = 0;
                        endGame(livesLabel);
                        return;
                    }


                    score++;
                    scoreLabel.setText("Score: " + score);
                    speed += 0.05;  //0.05

                    chooseNextItem(normalItem, dangerousItem);
                }
            }
        }
        .start();

        stage.setScene(scene);
        stage.setTitle("Falling Game");
        stage.show();
    }


    private void endGame(Label label) {
        gameOver = true;
        label.setStyle("-fx-font-size: 30px; -fx-text-fill: purple;");
        label.setText("GAME OVER!");
    }


    private void resetItem(ImageView item) {
        item.setLayoutX(Math.random() * 700);
        item.setLayoutY(0);
    }


    private void chooseNextItem(ImageView normal, ImageView danger) {

        boolean dropDangerous = Math.random() < 0.10; // 0.10 = 10%

        if (dropDangerous) {
            activeItem = danger;
            danger.setVisible(true);
            normal.setVisible(false);
            resetItem(danger);
        } else {
            activeItem = normal;
            normal.setVisible(true);
            danger.setVisible(false);
            resetItem(normal);
        }
    }


    public static void main(String[] args) {
        launch();
    }
}