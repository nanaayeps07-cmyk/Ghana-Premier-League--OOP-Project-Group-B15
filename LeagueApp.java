import java.util.ArrayList;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class LeagueApp extends Application {

    // all the teams in the league
    private ArrayList<Team> teams = new ArrayList<>();
    private LeagueTable table = new LeagueTable();

    // shows success and error messages at the bottom of the window
    private Label message = new Label("Welcome to the Ghana Premier League Manager");

    // drop downs that need to be refreshed when a team is added
    private ComboBox<String> playerTeamBox = new ComboBox<>();
    private ComboBox<String> homeBox = new ComboBox<>();
    private ComboBox<String> awayBox = new ComboBox<>();
    private ComboBox<String> scorerBox = new ComboBox<>();

    private TextArea teamList = new TextArea();
    private TextArea squadArea = new TextArea();
    private TextArea tableArea = new TextArea();

    @Override
    public void start(Stage stage) {
        TabPane tabs = new TabPane();
        tabs.getTabs().add(new Tab("Teams", teamsTab()));
        tabs.getTabs().add(new Tab("Players", playersTab()));
        tabs.getTabs().add(new Tab("Matches", matchesTab()));
        tabs.getTabs().add(new Tab("League Table", tableTab()));
        for (Tab t : tabs.getTabs()) {
            t.setClosable(false);
        }

        BorderPane root = new BorderPane();
        root.setCenter(tabs);
        root.setBottom(message);
        BorderPane.setMargin(message, new Insets(10));

        stage.setTitle("Ghana Premier League Manager");
        stage.setScene(new Scene(root, 650, 500));
        stage.show();
    }

    // ---------- Teams tab ----------
    private VBox teamsTab() {
        TextField nameField = new TextField();
        TextField cityField = new TextField();
        TextField stadiumField = new TextField();
        TextField managerField = new TextField();
        Button addTeamButton = new Button("Add Team");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.addRow(0, new Label("Team name:"), nameField);
        form.addRow(1, new Label("City:"), cityField);
        form.addRow(2, new Label("Stadium:"), stadiumField);
        form.addRow(3, new Label("Manager:"), managerField);
        form.add(addTeamButton, 1, 4);

        teamList.setEditable(false);

        addTeamButton.setOnAction(e -> {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                message.setText("Please enter a team name.");
                return;
            }
            if (findTeam(name) != null) {
                message.setText(name + " is already in the league.");
                return;
            }
            Team team = new Team(null, "Ghana Premier League", 2026, name, 0, managerField.getText(), "",
                    stadiumField.getText(), cityField.getText(), 0, 0, 0, new Player[25]);
            teams.add(team);
            table.setTeamStandings(teams.toArray(new Team[0]));
            refreshTeamBoxes();
            teamList.appendText(name + " (" + cityField.getText() + ")\n");
            message.setText(name + " added.");
            nameField.clear();
            cityField.clear();
            stadiumField.clear();
            managerField.clear();
        });

        VBox box = new VBox(10, form, new Label("Teams in the league:"), teamList);
        box.setPadding(new Insets(15));
        return box;
    }

    // ---------- Players tab ----------
    private VBox playersTab() {
        TextField nameField = new TextField();
        TextField ageField = new TextField();
        TextField heightField = new TextField();
        TextField nationalityField = new TextField();
        TextField jerseyField = new TextField();
        ComboBox<String> positionBox = new ComboBox<>();
        positionBox.getItems().addAll("Goalkeeper", "Defender", "Midfielder", "Striker");
        Button addPlayerButton = new Button("Add Player");
        Button showSquadButton = new Button("Show Squad");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.addRow(0, new Label("Team:"), playerTeamBox);
        form.addRow(1, new Label("Name:"), nameField);
        form.addRow(2, new Label("Age:"), ageField);
        form.addRow(3, new Label("Height (m):"), heightField);
        form.addRow(4, new Label("Nationality:"), nationalityField);
        form.addRow(5, new Label("Jersey number:"), jerseyField);
        form.addRow(6, new Label("Position:"), positionBox);
        form.addRow(7, addPlayerButton, showSquadButton);

        squadArea.setEditable(false);

        addPlayerButton.setOnAction(e -> {
            Team team = findTeam(playerTeamBox.getValue());
            if (team == null || positionBox.getValue() == null) {
                message.setText("Please pick a team and a position.");
                return;
            }
            try {
                String name = nameField.getText().trim();
                int age = Integer.parseInt(ageField.getText().trim());
                double height = Double.parseDouble(heightField.getText().trim());
                String nationality = nationalityField.getText().trim();
                int jersey = Integer.parseInt(jerseyField.getText().trim());

                // make the right kind of player for the position picked
                Player player;
                String position = positionBox.getValue();
                if (position.equals("Goalkeeper")) {
                    player = new Goalkeeper(name, age, height, nationality, jersey);
                } else if (position.equals("Defender")) {
                    player = new Defender(name, age, height, nationality, jersey);
                } else if (position.equals("Midfielder")) {
                    player = new Midfielder(name, age, height, nationality, jersey, 0, 0, 0);
                } else {
                    player = new Striker(name, age, height, nationality, jersey);
                }

                team.addPlayer(player);
                message.setText(name + " added to " + team.getTeamName() + ".");
                nameField.clear();
                ageField.clear();
                heightField.clear();
                nationalityField.clear();
                jerseyField.clear();
            } catch (NumberFormatException ex) {
                message.setText("Age, height and jersey number must be numbers.");
            } catch (IllegalArgumentException | IllegalStateException ex) {
                // errors from Player and Team, e.g. jersey number taken
                message.setText(ex.getMessage());
            }
        });

        showSquadButton.setOnAction(e -> {
            Team team = findTeam(playerTeamBox.getValue());
            if (team == null) {
                message.setText("Please pick a team.");
                return;
            }
            squadArea.setText(team.getTeamName() + " squad:\n");
            for (Player p : team.getPlayers()) {
                if (p != null) {
                    // calculateRating() runs the version for that position (polymorphism)
                    double rating = Math.round(p.calculateRating() * 100) / 100.0;
                    squadArea.appendText("#" + p.getJerseyNo() + " " + p.getName() + " - "
                            + p.getClass().getSimpleName() + " - goals: " + p.getGoals()
                            + " - rating: " + rating + "\n");
                }
            }
        });

        VBox box = new VBox(10, form, squadArea);
        box.setPadding(new Insets(15));
        return box;
    }

    // ---------- Matches tab ----------
    private VBox matchesTab() {
        TextField homeGoalsField = new TextField();
        TextField awayGoalsField = new TextField();
        Button loadScorersButton = new Button("Load Players");
        Button addGoalButton = new Button("Add Goal");
        Button recordButton = new Button("Record Result");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.addRow(0, new Label("Home team:"), homeBox);
        form.addRow(1, new Label("Away team:"), awayBox);
        form.addRow(2, new Label("Home goals:"), homeGoalsField);
        form.addRow(3, new Label("Away goals:"), awayGoalsField);
        form.addRow(4, new Label("Goal scorer:"), scorerBox, loadScorersButton, addGoalButton);
        form.add(recordButton, 1, 5);

        // fills the scorer drop down with players from both teams
        loadScorersButton.setOnAction(e -> {
            scorerBox.getItems().clear();
            Team home = findTeam(homeBox.getValue());
            Team away = findTeam(awayBox.getValue());
            if (home == null || away == null) {
                message.setText("Pick the home and away teams first.");
                return;
            }
            addPlayersToScorerBox(home);
            addPlayersToScorerBox(away);
        });

        addGoalButton.setOnAction(e -> {
            Player scorer = findPlayer(scorerBox.getValue());
            if (scorer == null) {
                message.setText("Pick a goal scorer first.");
                return;
            }
            scorer.scoreGoal();
            message.setText("Goal added for " + scorer.getName() + ".");
        });

        recordButton.setOnAction(e -> {
            Team home = findTeam(homeBox.getValue());
            Team away = findTeam(awayBox.getValue());
            if (home == null || away == null) {
                message.setText("Please pick both teams.");
                return;
            }
            if (home == away) {
                message.setText("A team can't play against itself.");
                return;
            }
            try {
                int homeGoals = Integer.parseInt(homeGoalsField.getText().trim());
                int awayGoals = Integer.parseInt(awayGoalsField.getText().trim());

                Match match = new Match(null, "Ghana Premier League", 2026, home, away, "", 0, 0);
                match.recordScore(homeGoals, awayGoals);
                table.update(match);

                // every player who is allowed to play gets the match counted
                playFullMatch(home);
                playFullMatch(away);

                Team winner = match.getWinner();
                if (winner == null) {
                    message.setText("Result saved: it's a draw.");
                } else {
                    message.setText("Result saved: " + winner.getTeamName() + " won.");
                }
                homeGoalsField.clear();
                awayGoalsField.clear();
                showTable();
            } catch (NumberFormatException ex) {
                message.setText("Goals must be whole numbers.");
            } catch (IllegalArgumentException ex) {
                message.setText(ex.getMessage());
            }
        });

        VBox box = new VBox(10, form,
                new Label("Tip: add each goal scorer first, then click Record Result."));
        box.setPadding(new Insets(15));
        return box;
    }

    // ---------- League Table tab ----------
    private VBox tableTab() {
        Button refreshButton = new Button("Refresh Table");
        tableArea.setEditable(false);
        tableArea.setStyle("-fx-font-family: monospace;");
        refreshButton.setOnAction(e -> showTable());

        VBox box = new VBox(10, refreshButton, tableArea);
        box.setPadding(new Insets(15));
        return box;
    }

    // ---------- helper methods ----------

    // writes the standings into the table text area
    private void showTable() {
        tableArea.setText("Pos  Team                  W   D   L   Pts\n");
        Team[] standings = table.getTeamStandings();
        for (int i = 0; i < standings.length; i++) {
            Team t = standings[i];
            int points = t.getWins() * 3 + t.getDraws();
            tableArea.appendText(padRight((i + 1) + "", 5) + padRight(t.getTeamName(), 22)
                    + padRight(t.getWins() + "", 4) + padRight(t.getDraws() + "", 4)
                    + padRight(t.getLosses() + "", 4) + points + "\n");
        }
    }

    // adds spaces so the table columns line up
    private String padRight(String text, int width) {
        while (text.length() < width) {
            text = text + " ";
        }
        return text;
    }

    private Team findTeam(String name) {
        if (name == null) {
            return null;
        }
        for (Team t : teams) {
            if (t.getTeamName().equals(name)) {
                return t;
            }
        }
        return null;
    }

    // scorer names are saved as "Team - Name" so players from both teams can be told apart
    private Player findPlayer(String label) {
        if (label == null) {
            return null;
        }
        for (Team t : teams) {
            for (Player p : t.getPlayers()) {
                if (p != null && label.equals(t.getTeamName() + " - " + p.getName())) {
                    return p;
                }
            }
        }
        return null;
    }

    private void addPlayersToScorerBox(Team team) {
        for (Player p : team.getPlayers()) {
            if (p != null) {
                scorerBox.getItems().add(team.getTeamName() + " - " + p.getName());
            }
        }
    }

    private void playFullMatch(Team team) {
        for (Player p : team.getPlayers()) {
            if (p != null) {
                if (p.isEligibleToPlay()) {
                    p.playMatch(90);
                } else if (p.isSentOff()) {
                    // they missed this match, so the ban is now served
                    p.serveBan();
                }
            }
        }
    }

    // keeps all the team drop downs up to date
    private void refreshTeamBoxes() {
        playerTeamBox.getItems().clear();
        homeBox.getItems().clear();
        awayBox.getItems().clear();
        for (Team t : teams) {
            playerTeamBox.getItems().add(t.getTeamName());
            homeBox.getItems().add(t.getTeamName());
            awayBox.getItems().add(t.getTeamName());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
