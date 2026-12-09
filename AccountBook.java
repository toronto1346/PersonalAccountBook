import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// 거래 내역을 관리하는 클래스
public class AccountBook {
    private final ArrayList<Transaction> transactions;
    private int nextId;

    // 가계부 생성자
    public AccountBook() {
        transactions = new ArrayList<>();
        nextId = 1;
    }

    // 새로운 거래 등록
    public Transaction addTransaction(LocalDate date, String type,
                                      long amount, String category,
                                      String memo) {
        Transaction t = new Transaction(
            nextId, date, type, amount, category, memo
        );

        transactions.add(t);
        nextId++;
        return t;
    }

    // 전체 거래 목록 반환
    public List<Transaction> getAllTransactions() {
        return Collections.unmodifiableList(transactions);
    }

    // 거래 번호로 검색
    public Transaction findById(int id) {
        for (Transaction t : transactions) {
            if (t.getId() == id)
                return t;
        }
        return null;
    }

    // 거래 정보 수정
    public boolean updateTransaction(int id, LocalDate date,
                                     String type, long amount,
                                     String category, String memo) {
        for (int i = 0; i < transactions.size(); i++) {
            if (transactions.get(i).getId() == id) {
                Transaction updated = new Transaction(
                    id, date, type, amount, category, memo
                );

                transactions.set(i, updated);
                return true;
            }
        }
        return false;
    }

    // 거래 번호로 삭제
    public boolean deleteTransaction(int id) {
        for (int i = 0; i < transactions.size(); i++) {
            if (transactions.get(i).getId() == id) {
                transactions.remove(i);
                return true;
            }
        }
        return false;
    }

    // 특정 날짜의 거래 검색
    public List<Transaction> searchByDate(LocalDate date) {
        ArrayList<Transaction> result = new ArrayList<>();

        for (Transaction t : transactions) {
            if (t.getDate().equals(date))
                result.add(t);
        }
        return result;
    }

    // 카테고리로 거래 검색
    public List<Transaction> searchByCategory(String category) {
        ArrayList<Transaction> result = new ArrayList<>();

        for (Transaction t : transactions) {
            if (t.getCategory().equalsIgnoreCase(category.trim()))
                result.add(t);
        }
        return result;
    }

    // 파일에서 읽은 거래 추가
    public void addLoadedTransaction(Transaction t) {
        if (findById(t.getId()) != null)
            throw new IllegalArgumentException("중복 거래 번호");

        transactions.add(t);
        nextId = Math.max(nextId, t.getId() + 1);
    }
}
