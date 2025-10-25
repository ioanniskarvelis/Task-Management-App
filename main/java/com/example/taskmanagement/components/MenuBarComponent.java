package com.example.taskmanagement.components;

import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.application.Platform;

public class MenuBarComponent {

    private MenuItem loginMenuItem;
    private MenuItem logoutMenuItem;
    private MenuItem createProfileMenuItem;
    private MenuItem newTaskMenuItem;
    private MenuItem myTasksMenuItem;

    public MenuBar getMenuBar() {
        MenuBar menuBar = new MenuBar();

        // File menu
        Menu fileMenu = new Menu("Τask");
        newTaskMenuItem = new MenuItem("New Task");
        newTaskMenuItem.setDisable(true);
        myTasksMenuItem = new MenuItem("My Tasks");
        myTasksMenuItem.setDisable(true); // Initially disabled for Guest
        MenuItem exit = new MenuItem("Exit");
        exit.setOnAction(e -> handleExit());
        fileMenu.getItems().addAll(newTaskMenuItem, myTasksMenuItem, exit);

        // User menu
        Menu userMenu = new Menu("User");
        loginMenuItem = new MenuItem("Login");
        logoutMenuItem = new MenuItem("Logout");
        createProfileMenuItem = new MenuItem("Create Profile");
        logoutMenuItem.setDisable(true); // Disabled initially

        userMenu.getItems().addAll(loginMenuItem, logoutMenuItem, createProfileMenuItem);

        // Help menu
        Menu helpMenu = new Menu("Help");
        MenuItem about = new MenuItem("About");
        helpMenu.getItems().add(about);

        menuBar.getMenus().addAll(fileMenu, userMenu, helpMenu);
        return menuBar;
    }

    public MenuItem getLoginMenuItem() {
        return loginMenuItem;
    }

    public MenuItem getLogoutMenuItem() {
        return logoutMenuItem;
    }
    public MenuItem getCreateProfileMenuItem() {
        return createProfileMenuItem;
    }
    public MenuItem getNewTaskMenuItem() {
        return newTaskMenuItem;
    }
    public MenuItem getMyTasksMenuItem() {
        return myTasksMenuItem;
    }
    public void updateUserMenuItems(boolean isLoggedIn) {
        loginMenuItem.setDisable(isLoggedIn);
        createProfileMenuItem.setDisable(isLoggedIn);
        logoutMenuItem.setDisable(!isLoggedIn);
        newTaskMenuItem.setDisable(!isLoggedIn);
        myTasksMenuItem.setDisable(!isLoggedIn);
    }
    private void handleExit() {
        Platform.exit(); // Close the application
    }


}
