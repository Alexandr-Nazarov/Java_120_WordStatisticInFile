package wordStatisticInFile;

import java.io.*;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static java.lang.Character.UnicodeBlock.CYRILLIC;
import static java.lang.Character.UnicodeBlock.of;

/**
 * Класс, анализирующий текст на русском языке и строит частотный словарь слов
 */
public class WordsStatistic {

    private static final String ALPH = "report-by-alph.txt";           // слова, отсортированные по алфавиту
    private static final String ALPH_REV = "report-by-alph-rev.txt";   // в порядке обратного словаря
    private static final String FREQ = "report-by-freq.txt";           // по убыванию частоты

    private final Map<String, Integer> dictionary = new HashMap<>(); //словарь

    /**
     * Добавляет слово в словарь
     *
     * @param word слово
     */
    private void addWord(StringBuilder word) {
        if (!word.isEmpty()) {
            if (!dictionary.containsKey(word.toString())) {
                dictionary.put(word.toString(), 1);
            } else {
                dictionary.put(word.toString(), dictionary.get(word.toString()) + 1);
            }
            word.setLength(0);
        }
    }

    /**
     * Вычисляет общее количество слов
     *
     * @return количество слов
     */
    private int totalWord() {
        int total = 0;  //всего слов
        for (Integer value : dictionary.values()) {
            total += value;
        }
        return total;
    }

    /**
     * Сохраняет статистику в файл
     *
     * @param filename имя файла
     * @param data     массив словаря
     * @param total    всего строк
     * @throws IOException ошибка создания файла
     */
    private void saveToFile(String filename, Map.Entry<String, Integer>[] data, int total) throws IOException {
        File newFile = new File(filename);
        if (!newFile.exists()) {
            try {
                newFile.createNewFile();
            } catch (IOException e) {
                System.out.println("Ошибка создания файла: " + filename);
            }
        }

        try (FileWriter writer = new FileWriter(filename)) {
            writer.write(String.format(
                    "%20s\t%20s\t%25s\t%10s%n",
                    "Слово",
                    "Абсолютная частота",
                    "Относительная частота",
                    "Всего слов"));

            for (Map.Entry<String, Integer> x : data) {
                float relativeFrequency = (float) x.getValue() / total;
                writer.write(String.format(
                        "%20s\t%20d\t%25.2f\t%10d%n",
                        x.getKey(),
                        x.getValue(),
                        (double) x.getValue() / total,
                        total));
            }
            writer.close();
        }
    }

    /**
     * Сортировка в порядке обратного словаря
     *
     * @param str1 строка 1
     * @param str2 строка 2
     * @return результат сравнения
     */
    private int compareByBack(String str1, String str2) {
        int letterNumber1 = str1.length() - 1;
        int letterNumber2 = str2.length() - 1;

        while (letterNumber1 >= 0 && letterNumber2 >= 0) {
            int compare = Character.compare(str1.charAt(letterNumber1), str2.charAt(letterNumber2));
            if (compare != 0) {
                return compare;
            }
            --letterNumber1;
            --letterNumber2;
        }
        return letterNumber1 - letterNumber2;
    }

    /**
     * Читает файл
     *
     * @param fileName имя файла
     */
    public void readFile(String fileName) throws IOException {
        File file = new File(fileName);
        if (!file.exists()) {
            throw new IOException("Файла не существует");
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.toUpperCase();
                int letterNumber = 0;
                int wordBegin = letterNumber;                       //начало слова на CYRILLIC
                StringBuilder cyrWord = new StringBuilder();        //слово на CYRILLIC
                while (letterNumber < line.length()) {

                    char letter = line.charAt(letterNumber);

                    if (of(letter) != CYRILLIC && letter != '-') {   //пропустить не CYRILLIC
                        addWord(cyrWord);
                        ++letterNumber;
                        continue;
                    }

                    if (of(letter) == CYRILLIC || letter == '-') {
                        cyrWord.append(letter);
                        ++letterNumber;
                    }
                }
                addWord(cyrWord);
            }
            reader.close();
        }
    }

    /**
     * Сохраняет отчеты
     */
    public void saveStatistic() throws IOException {
        int total = totalWord();
        Map.Entry<String, Integer>[] data = dictionary.entrySet().toArray(new Map.Entry[0]);

        Arrays.sort(data,
                (Map.Entry<String, Integer> e1, Map.Entry<String, Integer> e2) -> e1.getKey().compareTo(e2.getKey()));
        saveToFile(ALPH, data, total);

        Arrays.sort(data,
                (Map.Entry<String, Integer> e1, Map.Entry<String, Integer> e2) -> compareByBack(e1.getKey(), e2.getKey()));
        saveToFile(ALPH_REV, data, total);

        Arrays.sort(data,
                (Map.Entry<String, Integer> e1, Map.Entry<String, Integer> e2) ->
                {
                    int res = e2.getValue() - e1.getValue();
                    return (res == 0 ? e1.getKey().compareTo(e2.getKey()) : res);
                });
        saveToFile(FREQ, data, total);
    }

    /**
     * Получить словарь
     *
     * @return словарь
     */
    public final Map<String, Integer> getDictionary() {
        return dictionary;
    }

}
