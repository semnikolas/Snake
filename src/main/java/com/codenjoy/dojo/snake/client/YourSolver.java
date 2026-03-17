package com.codenjoy.dojo.snake.client;

/*-
 * #%L
 * Codenjoy - it's a dojo-like platform from developers to developers.
 * %%
 * Copyright (C) 2018 Codenjoy
 * %%
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as
 * published by the Free Software Foundation, either version 3 of the
 * License, or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public
 * License along with this program.  If not, see
 * <http://www.gnu.org/licenses/gpl-3.0.html>.
 * #L%
 */


import com.codenjoy.dojo.client.Solver;
import com.codenjoy.dojo.client.WebSocketRunner;
import com.codenjoy.dojo.services.Dice;
import com.codenjoy.dojo.services.Direction;
import com.codenjoy.dojo.services.Point;
import com.codenjoy.dojo.services.RandomDice;

import java.util.*;


/**
 * User: your name
 */
public class YourSolver implements Solver<Board> {

    private Dice dice;
    private Board board;

    public YourSolver(Dice dice) {
        this.dice = dice;
    }

    private static final int MAX_SAFE_LENGTH = 60;

    public Direction getNextStep(Board board) {
        Point head = board.getHead();
        List<Point> snake = board.getSnake();
        Point apple = board.getApples().getFirst();
        List<Point> stones = board.getStones();


        Set<Point> obstacles = new HashSet<>();
        obstacles.addAll(board.getWalls());
        obstacles.addAll(snake);


        if (snake.size() > MAX_SAFE_LENGTH && !stones.isEmpty()) {
            Point nearestStone = findNearest(head, stones);
            // При поиске пути к камню сам камень не должен быть препятствием
            Set<Point> obsWithoutStones = new HashSet<>(obstacles);
            Direction toStone = bfs(head, nearestStone, obsWithoutStones);
            if (toStone != Direction.STOP) return toStone;
        }


        Set<Point> obsWithStones = new HashSet<>(obstacles);
        obsWithStones.addAll(stones);
        Direction toApple = bfs(head, apple, obsWithStones);
        if (toApple != Direction.STOP) return toApple;


        if (!snake.isEmpty()) {
            Point tail = snake.get(snake.size() - 1);
            Set<Point> obsWithoutTail = new HashSet<>(obsWithStones);
            obsWithoutTail.remove(tail);
            Direction toTail = bfs(head, tail, obsWithoutTail);
            if (toTail != Direction.STOP) return toTail;
        }


        for (Direction dir : Direction.onlyDirections()) {
            Point next = dir.change(head);
            if (!obstacles.contains(next)) return dir;
        }
        return Direction.STOP;
    }

    private Direction bfs(Point start, Point target, Set<Point> obstacles) {
        if (start.equals(target)) return Direction.STOP;

        Queue<Node> queue = new LinkedList<>();
        Set<Point> visited = new HashSet<>(obstacles);

        for (Direction dir : Direction.onlyDirections()) {
            Point next = dir.change(start);
            if (!visited.contains(next)) {
                if (next.equals(target)) return dir;
                visited.add(next);
                queue.add(new Node(next, dir));
            }
        }

        while (!queue.isEmpty()) {
            Node current = queue.poll();
            for (Direction dir : Direction.onlyDirections()) {
                Point neighbor = dir.change(current.point);

                if (neighbor.equals(target)) return current.firstStep;

                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    queue.add(new Node(neighbor, current.firstStep));
                }
            }
        }
        return Direction.STOP;
    }

    private Point findNearest(Point head, List<Point> targets) {
        return targets.stream().min(Comparator.comparingInt(p -> Math.abs(p.getX() - head.getX()) + Math.abs(p.getY() - head.getY()))).orElse(targets.get(0));
    }

    private static class Node {
        Point point;
        Direction firstStep;

        Node(Point p, Direction d) {
            this.point = p;
            this.firstStep = d;
        }
    }

    @Override
    public String get(Board board) {
        this.board = board;
        System.out.println(board.toString());

        return getNextStep(board).toString();
    }

    public static void main(String[] args) {
        WebSocketRunner.runClient(
                // paste here board page url from browser after registration
                "http://165.227.157.4/codenjoy-contest/board/player/mqpz0qbbdtw8w1nrag8i?code=2078821761936403849", new YourSolver(new RandomDice()), new Board());
    }


}
