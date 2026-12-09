import java.util.*;

public class SmartSearch {

    private static final Map<String, List<String>> SYNONYMS = new HashMap<>();

    // сюда добавляем группы слов; каждое слово группы запоминает остальные
    private static void addGroup(String... words) {
        for (String word : words) {
            List<String> others = new ArrayList<>();
            for (String other : words) {
                if (!other.equals(word)) others.add(other);
            }
            SYNONYMS.put(word, others);
        }
    }

    // сам словарь
    static {
        addGroup("жена", "супруга");
        addGroup("муж", "супруг");
        addGroup("отец", "папа", "батя");
        addGroup("мать", "мама");
        addGroup("ребенок", "дети", "сын", "дочь");
        addGroup("любовь", "романтика", "влюбленные", "свидание");
        addGroup("друг", "приятель", "дружба");
        addGroup("смешной", "комедия", "юмор", "веселый");
        addGroup("страшный", "ужас", "жуткий", "хоррор");
        addGroup("грустный", "печальный", "трагедия", "слезы");
        addGroup("убийство", "убийца", "маньяк", "киллер");
        addGroup("полиция", "полицейский", "сыщик", "следователь");
        addGroup("преступник", "бандит", "гангстер", "мафия");
        addGroup("ограбление", "кража", "вор", "грабитель");
        addGroup("тюрьма", "заключенный", "побег");
        addGroup("война", "военный", "битва", "солдат");
        addGroup("космос", "галактика", "планета", "астронавт", "космонавт");
        addGroup("пришелец", "инопланетянин", "чужой");
        addGroup("робот", "андроид");
        addGroup("магия", "волшебство", "колдун", "волшебник");
        addGroup("дракон", "чудовище", "монстр");
        addGroup("путешествие", "дорога", "приключение");
        addGroup("море", "океан", "корабль", "пират", "остров");
        addGroup("школа", "ученик", "учитель");
        addGroup("деньги", "богатство", "миллионер");
        addGroup("собака", "пес", "щенок");
    }

    // нижний регистр, ё заменяем на е
    private static String normalize(String s) {
        return s.toLowerCase().replace('ё', 'е');
    }

    // разбить текст на слова
    private static List<String> tokens(String s) {
        List<String> result = new ArrayList<>();
        for (String w : normalize(s).split("[^а-яa-z0-9]+")) {
            if (!w.isEmpty()) result.add(w);
        }
        return result;
    }

    // типо извлечение корня. так находятся разные формы (жена, жены, женой)
    private static String stem(String word) {
        int n = Math.min(word.length(), Math.min(5, Math.max(3, word.length() - 2)));
        return word.substring(0, n);
    }

    // если слово запроса записано с опечаткой, ищем похожее слово в словаре синонимов
    private static String findKey(String word) {
        if (SYNONYMS.containsKey(word)) return word;
        if (word.length() < 4) return null;
        for (String key : SYNONYMS.keySet()) {
            if (distance(word, key) <= 1) return key;
        }
        return null;
    }

    public static List<Movie> search(List<Movie> movies, String query) {
        // для каждого слова запроса готовим варианты:
        // первый вариант - начало самого слова, остальные - его синонимы целиком
        List<List<String>> queryVariants = new ArrayList<>();
        List<String> queryWords = new ArrayList<>();
        for (String word : tokens(query)) {
            if (word.length() <= 3) continue; // "про", "для", "что" и т.п. пропускаем
            List<String> variants = new ArrayList<>();
            variants.add(stem(word));
            String key = findKey(word);
            if (key != null) {
                variants.addAll(SYNONYMS.get(key));
            }
            queryVariants.add(variants);
            queryWords.add(word);
        }

        // считаем очки каждого фильма: сколько слов запроса в нём нашлось
        List<Integer> scores = new ArrayList<>();
        int best = 0;
        for (Movie m : movies) {
            List<String> words = tokens(m.getTitle() + " " + m.getGenre() + " " + m.getDescription());
            int score = 0;
            for (int i = 0; i < queryVariants.size(); i++) {
                if (matches(words, queryVariants.get(i), queryWords.get(i))) {
                    score++;
                }
            }
            scores.add(score);
            if (score > best) {
                best = score;
            }
        }

        // оставляем только фильмы с самым высоким счётом
        List<Movie> result = new ArrayList<>();
        if (best > 0) {
            for (int i = 0; i < movies.size(); i++) {
                if (scores.get(i) == best) {
                    result.add(movies.get(i));
                }
            }
        }
        return result;
    }

    // есть ли среди слов фильма слово, которое подходит под запрос
    private static boolean matches(List<String> words, List<String> variants, String queryWord) {
        for (String w : words) {
            // 1) слово начинается с основы слова запроса или с синонима
            for (String v : variants) {
                if (w.startsWith(v)) return true;
            }
            // 2) слово похоже на слово запроса, то есть есть опечатка
            if (closeTo(w, queryWord)) return true;
        }
        return false;
    }

    // похоже ли слово фильма на слово запроса (с учётом окончаний и опечаток)
    private static boolean closeTo(String w, String queryWord) {
        int n = queryWord.length();
        if (n < 4) return false;                  // в коротких словах опечатки не ищем
        int maxErrors = (n >= 9) ? 2 : 1;         // в длинных словах две ошибки
        for (int len = n - 1; len <= n + 1; len++) {
            if (w.length() >= len && distance(w.substring(0, len), queryWord) <= maxErrors) {
                return true;
            }
        }
        return false;
    }

    // расстояние Левенштейна: сколько правок отделяет одно слово от другого.
    // Правка: заменить, вставить или удалить букву; плюс - поменять две соседние буквы местами.
    private static int distance(String a, String b) {
        int[][] d = new int[a.length() + 1][b.length() + 1];
        for (int i = 0; i <= a.length(); i++) d[i][0] = i;
        for (int j = 0; j <= b.length(); j++) d[0][j] = j;
        for (int i = 1; i <= a.length(); i++) {
            for (int j = 1; j <= b.length(); j++) {
                int cost = (a.charAt(i - 1) == b.charAt(j - 1)) ? 0 : 1;
                d[i][j] = Math.min(Math.min(d[i - 1][j] + 1, d[i][j - 1] + 1), d[i - 1][j - 1] + cost);
                if (i > 1 && j > 1
                        && a.charAt(i - 1) == b.charAt(j - 2)
                        && a.charAt(i - 2) == b.charAt(j - 1)) {
                    d[i][j] = Math.min(d[i][j], d[i - 2][j - 2] + 1);
                }
            }
        }
        return d[a.length()][b.length()];
    }
}