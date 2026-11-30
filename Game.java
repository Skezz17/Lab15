package ru.guu;

import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Game {
    private final int width;
    private final int height;
    private static final int PLAYER_SIZE = 30;
    private static final int OBSTACLE_SIZE = 40;
    private static final int MOVE_STEP = 10;

    private double playerX;
    private double playerY;
    private final Rectangle player;
    private final List<Rectangle> obstacles = new ArrayList<>();
    private final Random random = new Random();

    private int score;
    private int collisionCount;

    public Game(int width, int height) {
        this.width = width;
        this.height = height;
        playerX = width / 2.0 - PLAYER_SIZE / 2.0;
        playerY = height / 2.0 - PLAYER_SIZE / 2.0;
        player = new Rectangle(PLAYER_SIZE, PLAYER_SIZE, Color.DODGERBLUE);
        player.setX(playerX);
        player.setY(playerY);
        createObstacles(6);
    }

    private void createObstacles(int count) {
        for (int i = 0; i < count; i++) {
            Rectangle obstacle = new Rectangle(OBSTACLE_SIZE, OBSTACLE_SIZE, Color.INDIANRED);
            obstacles.add(obstacle);
            placeObstacle(obstacle);
        }
    }

    private void placeObstacle(Rectangle obstacle) {
        // Ограниченное число попыток: не ставим препятствие рядом со стартом игрока.
        for (int attempt = 0; attempt < 100; attempt++) {
            double x = random.nextInt(width - OBSTACLE_SIZE);
            double y = random.nextInt(height - OBSTACLE_SIZE);
            Rectangle candidate = new Rectangle(x, y, OBSTACLE_SIZE, OBSTACLE_SIZE);
            Rectangle start = new Rectangle(width / 2.0 - PLAYER_SIZE / 2.0,
                    height / 2.0 - PLAYER_SIZE / 2.0, PLAYER_SIZE, PLAYER_SIZE);
            if (!candidate.getBoundsInParent().intersects(start.getBoundsInParent())) {
                boolean overlaps = false;
                for (Rectangle other : obstacles) {
                    if (other != obstacle && candidate.getBoundsInParent().intersects(other.getBoundsInParent())) {
                        overlaps = true;
                        break;
                    }
                }
                if (!overlaps) {
                    obstacle.setX(x);
                    obstacle.setY(y);
                    return;
                }
            }
        }
        // Запасной вариант остаётся в пределах игрового поля.
        obstacle.setX(20 + obstacles.indexOf(obstacle) * 55);
        obstacle.setY(20);
    }

    public Rectangle getPlayer() {
        return player;
    }

    public List<Rectangle> getObstacles() {
        return obstacles;
    }

    public int getScore() {
        return score;
    }

    public int getCollisionCount() {
        return collisionCount;
    }

    public void handleKeyPress(KeyCode keyCode) {
        double oldX = playerX;
        double oldY = playerY;

        switch (keyCode) {
            case UP -> playerY = Math.max(0, playerY - MOVE_STEP);
            case DOWN -> playerY = Math.min(height - PLAYER_SIZE, playerY + MOVE_STEP);
            case LEFT -> playerX = Math.max(0, playerX - MOVE_STEP);
            case RIGHT -> playerX = Math.min(width - PLAYER_SIZE, playerX + MOVE_STEP);
            default -> { return; }
        }

        // Если координаты не изменились (например, игрок упёрся в стену), очко не даём.
        if (playerX == oldX && playerY == oldY) {
            return;
        }

        player.setX(playerX);
        player.setY(playerY);

        if (hasCollision()) {
            collisionCount++;
            resetRound();
        } else {
            score++;
        }
    }

    private boolean hasCollision() {
        for (Rectangle obstacle : obstacles) {
            if (player.getBoundsInParent().intersects(obstacle.getBoundsInParent())) {
                return true;
            }
        }
        return false;
    }

    public void resetRound() {
        playerX = width / 2.0 - PLAYER_SIZE / 2.0;
        playerY = height / 2.0 - PLAYER_SIZE / 2.0;
        player.setX(playerX);
        player.setY(playerY);
        score = 0;

        // Перемещаем существующие препятствия вместо создания новых фигур.
        for (Rectangle obstacle : obstacles) {
            placeObstacle(obstacle);
        }
    }
}
