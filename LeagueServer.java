import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

// Runs the league project behind index.html (no JavaFX).
// The browser page (index.html + style.css + app.js) is the GUI.
// This class only serves those files and answers the page's requests
// using the league classes: League, Team, Player (and its positions), Match, Fixture, LeagueTable.
public class LeagueServer {

    private static final String LEAGUE_NAME = "Ghana Premier League";
    private static final int SEASON = 2026;

    private static League league = new League(new String[0], LEAGUE_NAME, SEASON);
    private static LeagueTable table = new LeagueTable(new String[0], LEAGUE_NAME, SEASON, new Team[0]);
    private static ArrayList<Team> teams = new ArrayList<>();
    private static ArrayList<Fixture> fixtures = new ArrayList<>();

    // our own dataset of 12 teams (edit these names to change the sample league)
    private static final String[] SAMPLE_TEAMS = {
        "Asante Kotoko", "Accra Hearts of Oak", "Medeama SC", "Aduana Stars",
        "Bechem United", "Dreams FC", "Berekum Chelsea", "Nsoatreman FC",
        "Samartex", "Karela United", "Heart of Lions", "Vision FC"
    };

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/", LeagueServer::handle);
        server.start();
        System.out.println("League Manager running. Open http://localhost:8080 in your browser.");

        // opens the page in the default browser so the address doesn't have to be typed
        try {
            java.awt.Desktop.getDesktop().browse(new java.net.URI("http://localhost:8080"));
        } catch (Exception e) {
            System.out.println("Could not open the browser by itself, please open the address above.");
        }
    }

    // ---------- every request comes through here ----------
    private static void handle(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();
        if (path.startsWith("/api/")) {
            api(ex, path);
        } else {
            serveFile(ex, path);
        }
    }

    // only these three files are ever served
    private static void serveFile(HttpExchange ex, String path) throws IOException {
        String name = path.equals("/") ? "index.html" : path.substring(1);
        String type;
        if (name.equals("index.html")) {
            type = "text/html; charset=utf-8";
        } else if (name.equals("style.css")) {
            type = "text/css; charset=utf-8";
        } else if (name.equals("app.js")) {
            type = "application/javascript; charset=utf-8";
        } else {
            send(ex, 404, "text/plain; charset=utf-8", "Not found");
            return;
        }
        Path file = Paths.get(name);
        if (!Files.exists(file)) {
            send(ex, 404, "text/plain; charset=utf-8", name + " is missing. Run LeagueServer from the folder that has it.");
            return;
        }
        send(ex, 200, type, new String(Files.readAllBytes(file), StandardCharsets.UTF_8));
    }

    // ---------- the API the page talks to ----------
    private static void api(HttpExchange ex, String path) throws IOException {
        String json;
        if (path.equals("/api/state")) {
            json = stateJson();
        } else {
            String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            Map<String, String> form = parseForm(body);
            boolean ok = true;
            String msg;
            try {
                msg = doAction(path, form);
            } catch (NumberFormatException e) {
                ok = false;
                msg = "Age, height, jersey number, goals and week must be numbers.";
            } catch (IllegalArgumentException | IllegalStateException e) {
                // errors from Player, Team and Match, e.g. jersey number taken
                ok = false;
                msg = e.getMessage();
            }
            json = "{\"ok\":" + ok + ",\"message\":" + q(msg) + "}";
        }
        send(ex, 200, "application/json; charset=utf-8", json);
    }

    private static String doAction(String path, Map<String, String> f) {
        if (path.equals("/api/team")) {
            return addTeam(get(f, "name"), get(f, "city"), get(f, "stadium"), get(f, "manager"));
        } else if (path.equals("/api/seed")) {
            return loadSampleTeams();
        } else if (path.equals("/api/player")) {
            return addPlayer(f);
        } else if (path.equals("/api/action")) {
            return playerAction(f);
        } else if (path.equals("/api/match")) {
            return recordMatch(f);
        }
        return "Unknown action.";
    }

    // ---------- actions (same logic as the old LeagueApp) ----------
    private static String addTeam(String name, String city, String stadium, String manager) {
        name = name.trim();
        if (name.isEmpty()) {
            return "Please enter a team name.";
        }
        if (findTeam(name) != null) {
            return name + " is already in the league.";
        }
        Team team = new Team(new String[0], LEAGUE_NAME, SEASON, name, 0, manager, "",
                stadium, city, 0, 0, 0, new Player[25]);
        teams.add(team);
        league.addTeam(team);
        table.addStanding(team);
        return name + " added.";
    }

    private static String loadSampleTeams() {
        int added = 0;
        for (String name : SAMPLE_TEAMS) {
            if (findTeam(name) == null) {
                addTeam(name, "", "", "");
                added++;
            }
        }
        return added + " sample teams added.";
    }

    private static String addPlayer(Map<String, String> f) {
        Team team = findTeam(get(f, "team"));
        if (team == null) {
            return "Please pick a team.";
        }
        String name = get(f, "name").trim();
        int age = Integer.parseInt(get(f, "age").trim());
        double height = Double.parseDouble(get(f, "height").trim());
        String nationality = get(f, "nationality").trim();
        int jersey = Integer.parseInt(get(f, "jersey").trim());

        // make the right kind of player for the position picked
        Player player;
        String position = get(f, "position");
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
        return name + " added to " + team.getTeamName() + ".";
    }

    private static String playerAction(Map<String, String> f) {
        Player p = findPlayer(get(f, "player"));
        if (p == null) {
            return "Pick a player first.";
        }
        String action = get(f, "action");
        if (action.equals("goal")) {
            p.scoreGoal();
            return "Goal added for " + p.getName() + ".";
        } else if (action.equals("assist")) {
            p.recordAssist();
            return "Assist added for " + p.getName() + ".";
        } else if (action.equals("yellow")) {
            p.yellowCards();
            return "Yellow card for " + p.getName() + ".";
        } else if (action.equals("red")) {
            p.redCards();
            return "Red card for " + p.getName() + ". They miss the next match.";
        } else if (action.equals("injury")) {
            p.setInjured(!p.isInjured());
            return p.getName() + (p.isInjured() ? " is now injured." : " is fit again.");
        }
        return "Pick an action first.";
    }

    private static String recordMatch(Map<String, String> f) {
        Team home = findTeam(get(f, "home"));
        Team away = findTeam(get(f, "away"));
        if (home == null || away == null) {
            return "Please pick both teams.";
        }
        if (home == away) {
            return "A team can't play against itself.";
        }
        int homeGoals = Integer.parseInt(get(f, "homeGoals").trim());
        int awayGoals = Integer.parseInt(get(f, "awayGoals").trim());
        int week = Integer.parseInt(get(f, "week").trim());

        Match match = new Match(new String[0], LEAGUE_NAME, SEASON, home, away, get(f, "date"), 0, 0);
        match.recordScore(homeGoals, awayGoals);
        table.update(match);
        findOrCreateFixture(week).addMatch(match);

        // every player who is allowed to play gets the match counted
        playFullMatch(home);
        playFullMatch(away);

        Team winner = match.getWinner();
        if (winner == null) {
            return "Result saved: it's a draw.";
        }
        return "Result saved: " + winner.getTeamName() + " won.";
    }

    // ---------- helper methods ----------
    private static Team findTeam(String name) {
        for (Team t : teams) {
            if (t.getTeamName().equals(name)) {
                return t;
            }
        }
        return null;
    }

    // players are picked as "Team - Name" so players from different teams can be told apart
    private static Player findPlayer(String label) {
        for (Team t : teams) {
            for (Player p : t.getPlayers()) {
                if (p != null && label.equals(t.getTeamName() + " - " + p.getName())) {
                    return p;
                }
            }
        }
        return null;
    }

    private static Fixture findOrCreateFixture(int week) {
        for (Fixture fx : fixtures) {
            if (fx.getMatchWeekNo() == week) {
                return fx;
            }
        }
        Fixture fx = new Fixture(new String[0], LEAGUE_NAME, SEASON, week, new Match[0]);
        fixtures.add(fx);
        fixtures.sort((a, b) -> a.getMatchWeekNo() - b.getMatchWeekNo());
        return fx;
    }

    private static void playFullMatch(Team team) {
        for (Player p : team.getPlayers()) {
            if (p != null) {
                if (p.isEligibleToPlay()) {
                    p.playMatch(90);
                } else if (p.isSentOff()) {
                    p.serveBan(); // they missed this match, so the ban is served
                }
            }
        }
    }

    private static String get(Map<String, String> f, String key) {
        String value = f.get(key);
        return value == null ? "" : value;
    }

    // turns "a=1&b=hello+world" into a map
    private static Map<String, String> parseForm(String body) {
        Map<String, String> map = new HashMap<>();
        for (String pair : body.split("&")) {
            String[] parts = pair.split("=", 2);
            String key = URLDecoder.decode(parts[0], StandardCharsets.UTF_8);
            String value = parts.length > 1 ? URLDecoder.decode(parts[1], StandardCharsets.UTF_8) : "";
            map.put(key, value);
        }
        return map;
    }

    // ---------- building the JSON the page reads ----------
    private static String stateJson() {
        StringBuilder s = new StringBuilder();
        s.append("{\"league\":").append(q(league.getLeagueName()));
        s.append(",\"season\":").append(league.getCurrentSeason());
        s.append(",\"matchweeks\":").append(league.matchweek());

        s.append(",\"teams\":[");
        for (int i = 0; i < teams.size(); i++) {
            Team t = teams.get(i);
            if (i > 0) {
                s.append(",");
            }
            s.append("{\"name\":").append(q(t.getTeamName()));
            s.append(",\"city\":").append(q(t.getCity()));
            s.append(",\"stadium\":").append(q(t.getStadium()));
            s.append(",\"manager\":").append(q(t.getManagerName()));
            s.append(",\"players\":[");
            boolean first = true;
            for (Player p : t.getPlayers()) {
                if (p == null) {
                    continue;
                }
                if (!first) {
                    s.append(",");
                }
                first = false;
                // calculateRating() runs the version for that position (polymorphism)
                double rating = Math.round(p.calculateRating() * 100) / 100.0;
                s.append("{\"jersey\":").append(p.getJerseyNo());
                s.append(",\"name\":").append(q(p.getName()));
                s.append(",\"position\":").append(q(p.getClass().getSimpleName()));
                s.append(",\"goals\":").append(p.getGoals());
                s.append(",\"assists\":").append(p.getAssists());
                s.append(",\"yellow\":").append(p.getNoOfYellowCards());
                s.append(",\"red\":").append(p.getNoOfRedCards());
                s.append(",\"matches\":").append(p.getMatchesPlayed());
                s.append(",\"rating\":").append(rating);
                s.append(",\"injured\":").append(p.isInjured());
                s.append(",\"sentOff\":").append(p.isSentOff()).append("}");
            }
            s.append("]}");
        }

        s.append("],\"table\":[");
        Team[] standings = table.getTeamStandings();
        for (int i = 0; i < standings.length; i++) {
            Team t = standings[i];
            if (i > 0) {
                s.append(",");
            }
            s.append("{\"name\":").append(q(t.getTeamName()));
            s.append(",\"wins\":").append(t.getWins());
            s.append(",\"draws\":").append(t.getDraws());
            s.append(",\"losses\":").append(t.getLosses());
            s.append(",\"points\":").append(t.getWins() * 3 + t.getDraws()).append("}");
        }

        s.append("],\"fixtures\":[");
        for (int i = 0; i < fixtures.size(); i++) {
            Fixture fx = fixtures.get(i);
            if (i > 0) {
                s.append(",");
            }
            s.append("{\"week\":").append(fx.getMatchWeekNo()).append(",\"matches\":[");
            Match[] list = fx.getListMatch();
            for (int j = 0; j < list.length; j++) {
                if (j > 0) {
                    s.append(",");
                }
                s.append("{\"home\":").append(q(list[j].getHomeTeam().getTeamName()));
                s.append(",\"away\":").append(q(list[j].getAwayTeam().getTeamName()));
                s.append(",\"homeGoals\":").append(list[j].getHomeGoals());
                s.append(",\"awayGoals\":").append(list[j].getAwayGoals());
                s.append(",\"date\":").append(q(list[j].getDate())).append("}");
            }
            s.append("]}");
        }
        s.append("]}");
        return s.toString();
    }

    // wraps text in quotes so it is safe inside JSON
    private static String q(String text) {
        if (text == null) {
            text = "";
        }
        StringBuilder sb = new StringBuilder("\"");
        for (char c : text.toCharArray()) {
            if (c == '"') {
                sb.append("\\\"");
            } else if (c == '\\') {
                sb.append("\\\\");
            } else if (c == '\n') {
                sb.append("\\n");
            } else if (c < 32) {
                sb.append(' ');
            } else {
                sb.append(c);
            }
        }
        return sb.append("\"").toString();
    }

    private static void send(HttpExchange ex, int status, String type, String text) throws IOException {
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().add("Content-Type", type);
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = ex.getResponseBody()) {
            out.write(bytes);
        }
    }
}