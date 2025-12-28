package wordStatisticInFile;

import java.io.IOException;

/**
 * Приложение, анализирующее текст на русском языке и строит частотный словарь слов
 * На входе принимает список имен файлов из командной строки
 */


public class Main {

    public static void main(String[] args) {

        if (args.length == 0) {
            System.out.println("Укажите файлы в командной строке");
        }

        WordsStatistic statistic = new WordsStatistic();

        for (String file : args) {
            try {
                statistic.readFile(file);
            } catch (IOException e) {
                System.out.println("Ошибка " + file + ": " + e.getMessage());
                return;
            }
        }

        try {
            statistic.saveStatistic();
            System.out.println(statistic.getDictionary());
            System.out.println("Saved");
        } catch (IOException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }
}


