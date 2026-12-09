import java.io.IOException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

// 개인 가계부 프로그램 실행 클래스
public class Main {
    private final Scanner scanner = new Scanner(System.in);
    private final FileManager fileManager =
        new FileManager("transactions.csv");

    private AccountBook book;
    private final Statistics statistics = new Statistics();

    // 프로그램 시작 메소드
    public static void main(String[] args) {
        new Main().run();
    }

    // 메인 메뉴 출력
    private void showMenu() {
        System.out.println("\n==================================");
        System.out.println("       개인 가계부 관리 시스템");
        System.out.println("==================================");
        System.out.println("1. 수입 등록");
        System.out.println("2. 지출 등록");
        System.out.println("3. 전체 내역 조회");
        System.out.println("4. 내역 수정");
        System.out.println("5. 내역 삭제");
        System.out.println("6. 월별 수입/지출 통계");
        System.out.println("7. 카테고리별 지출 분석");
        System.out.println("8. 내역 검색");
        System.out.println("0. 프로그램 종료");
        System.out.println("==================================");
    }

    // 문자열 한 줄 입력
    private String readLine(String message) {
        System.out.print(message);
        return scanner.nextLine().trim();
    }

    // 정수 입력 및 예외 처리
    private int readInt(String message) {
        while (true) {
            try {
                return Integer.parseInt(readLine(message));
            } catch (NumberFormatException e) {
                System.out.println("정수를 입력해주세요.");
            }
        }
    }

    // 양수 금액만 입력받기
    private long readAmount() {
        while (true) {
            try {
                long amount = Long.parseLong(readLine("금액 : "));

                if (amount <= 0) {
                    System.out.println("0보다 큰 금액을 입력해주세요.");
                    continue;
                }
                return amount;
            } catch (NumberFormatException e) {
                System.out.println("올바른 금액을 입력해주세요.");
            }
        }
    }

    // 날짜 형식 검사
    private LocalDate readDate() {
        while (true) {
            try {
                return LocalDate.parse(
                    readLine("날짜 (YYYY-MM-DD) : ")
                );
            } catch (DateTimeParseException e) {
                System.out.println("날짜 형식이 잘못되었습니다.");
            }
        }
    }

    // 연도 및 월 입력
    private YearMonth readMonth() {
        while (true) {
            try {
                return YearMonth.parse(
                    readLine("조회할 월 (YYYY-MM) : ")
                );
            } catch (DateTimeParseException e) {
                System.out.println("YYYY-MM 형식으로 입력해주세요.");
            }
        }
    }

    // 공백이 아닌 문자열 입력
    private String readRequired(String message) {
        while (true) {
            String value = readLine(message);

            if (!value.isEmpty())
                return value;

            System.out.println("빈 값은 입력할 수 없습니다.");
        }
    }

    // 수입 또는 지출 유형 입력
    private String readType() {
        while (true) {
            String type = readLine("유형 (1. 수입 / 2. 지출) : ");

            if (type.equals("1"))
                return "INCOME";
            if (type.equals("2"))
                return "EXPENSE";

            System.out.println("1 또는 2를 입력해주세요.");
        }
    }

    // 거래 등록 기능
    private void addTransaction(String type) {
        System.out.println("\n[거래 등록]");

        LocalDate date = readDate();
        long amount = readAmount();
        String category = readRequired("카테고리 : ");
        String memo = readLine("내용 : ");

        book.addTransaction(date, type, amount, category, memo);
        System.out.println("거래 내역이 등록되었습니다.");
    }

    // 거래 목록 출력
    private void printTransactions(List<Transaction> list) {
        if (list.isEmpty()) {
            System.out.println("등록된 내역이 없습니다.");
            return;
        }

        System.out.println("\n번호 | 날짜 | 유형 | 금액 | 카테고리 | 내용");
        System.out.println("------------------------------------------");

        for (Transaction t : list)
            System.out.println(t);
    }

    // 전체 거래 조회 기능
    private void showAllTransactions() {
        System.out.println("\n[전체 내역 조회]");
        printTransactions(book.getAllTransactions());

        System.out.printf("\n현재 잔액 : %,d원%n",
            statistics.getTotalBalance(book));
    }

    // 거래 번호를 이용한 수정
    private boolean updateTransaction() {
        System.out.println("\n[내역 수정]");
        int id = readInt("수정할 거래 번호 : ");

        if (book.findById(id) == null) {
            System.out.println("해당 거래 번호가 없습니다.");
            return false;
        }

        // 새로운 정보를 입력받아 수정
        LocalDate date = readDate();
        String type = readType();
        long amount = readAmount();
        String category = readRequired("카테고리 : ");
        String memo = readLine("내용 : ");

        book.updateTransaction(
            id, date, type, amount, category, memo
        );

        System.out.println("거래 내역이 수정되었습니다.");
        return true;
    }

    // 거래 삭제 기능
    private boolean deleteTransaction() {
        System.out.println("\n[내역 삭제]");
        int id = readInt("삭제할 거래 번호 : ");

        Transaction t = book.findById(id);

        if (t == null) {
            System.out.println("해당 거래 번호가 없습니다.");
            return false;
        }

        System.out.println("삭제 대상 : " + t);
        String answer = readLine("삭제하시겠습니까? (y/n) : ");

        if (!answer.equalsIgnoreCase("y")) {
            System.out.println("삭제가 취소되었습니다.");
            return false;
        }

        book.deleteTransaction(id);
        System.out.println("거래 내역이 삭제되었습니다.");
        return true;
    }

    // 월별 수입과 지출 통계
    private void showMonthlyStatistics() {
        System.out.println("\n[월별 수입/지출 통계]");
        YearMonth month = readMonth();

        long income = statistics.getMonthlyIncome(book, month);
        long expense = statistics.getMonthlyExpense(book, month);
        long balance = statistics.getMonthlyBalance(book, month);

        System.out.println("\n조회 월 : " + month);
        System.out.printf("총수입 : %,d원%n", income);
        System.out.printf("총지출 : %,d원%n", expense);
        System.out.printf("잔액   : %,d원%n", balance);
    }

    // 카테고리별 지출 통계
    private void showCategoryStatistics() {
        System.out.println("\n[카테고리별 지출 분석]");
        YearMonth month = readMonth();

        Map<String, Long> result =
            statistics.getCategoryExpense(book, month);

        if (result.isEmpty()) {
            System.out.println("해당 월의 지출 내역이 없습니다.");
            return;
        }

        System.out.println("\n" + month + " 카테고리별 지출");

        for (Map.Entry<String, Long> entry : result.entrySet()) {
            System.out.printf("%s : %,d원%n",
                entry.getKey(), entry.getValue());
        }
    }

    // 날짜 및 카테고리 검색
    private void searchTransactions() {
        System.out.println("\n[내역 검색]");
        System.out.println("1. 날짜로 검색");
        System.out.println("2. 카테고리로 검색");

        int choice = readInt("선택 : ");

        if (choice == 1) {
            LocalDate date = readDate();
            printTransactions(book.searchByDate(date));
        } else if (choice == 2) {
            String category = readRequired("카테고리 : ");
            printTransactions(book.searchByCategory(category));
        } else {
            System.out.println("잘못된 메뉴입니다.");
        }
    }

    // 변경된 거래 내역 자동 저장
    private boolean saveData() {
        try {
            fileManager.saveToFile(book);
            System.out.println("파일 저장 완료.");
            return true;
        } catch (IOException e) {
            System.out.println("파일 저장 오류: " + e.getMessage());
            return false;
        }
    }

    // 프로그램 전체 실행
    public void run() {
        try {
            // 기존 파일에서 거래 정보 복구
            book = fileManager.loadFromFile();
            System.out.println("가계부 데이터를 불러왔습니다.");
        } catch (IOException e) {
            System.out.println("파일 불러오기 오류: " + e.getMessage());
            System.out.println("데이터 보호를 위해 실행을 종료합니다.");
            scanner.close();
            return;
        }

        boolean running = true;

        // 메뉴를 반복하여 실행
        while (running) {
            showMenu();
            int menu = readInt("메뉴 선택 >> ");
            boolean changed = false;

            try {
                switch (menu) {
                    case 1:
                        addTransaction("INCOME");
                        changed = true;
                        break;
                    case 2:
                        addTransaction("EXPENSE");
                        changed = true;
                        break;
                    case 3:
                        showAllTransactions();
                        break;
                    case 4:
                        changed = updateTransaction();
                        break;
                    case 5:
                        changed = deleteTransaction();
                        break;
                    case 6:
                        showMonthlyStatistics();
                        break;
                    case 7:
                        showCategoryStatistics();
                        break;
                    case 8:
                        searchTransactions();
                        break;
                    case 0:
                        System.out.println("프로그램을 종료합니다.");
                        running = false;
                        break;
                    default:
                        System.out.println("잘못된 메뉴입니다.");
                }

                // 데이터가 변경되면 CSV 파일 저장
                if (changed && !saveData()) {
                    System.out.println("저장되지 않은 변경사항이 있습니다.");
                    System.out.println("데이터 보호를 위해 실행을 종료합니다.");
                    running = false;
                }
            } catch (ArithmeticException e) {
                System.out.println("금액 계산 범위를 초과했습니다.");
            }
        }

        scanner.close();
    }
}
