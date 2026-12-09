import java.time.YearMonth;
import java.util.Map;
import java.util.TreeMap;

// 가계부 통계 계산 클래스
public class Statistics {

    // 특정 월의 수입 총합 계산
    public long getMonthlyIncome(AccountBook book, YearMonth month) {
        long sum = 0;

        for (Transaction t : book.getAllTransactions()) {
            if (YearMonth.from(t.getDate()).equals(month)
                    && t.getType().equals("INCOME")) {
                sum = Math.addExact(sum, t.getAmount());
            }
        }
        return sum;
    }

    // 특정 월의 지출 총합 계산
    public long getMonthlyExpense(AccountBook book, YearMonth month) {
        long sum = 0;

        for (Transaction t : book.getAllTransactions()) {
            if (YearMonth.from(t.getDate()).equals(month)
                    && t.getType().equals("EXPENSE")) {
                sum = Math.addExact(sum, t.getAmount());
            }
        }
        return sum;
    }

    // 특정 월의 잔액 계산
    public long getMonthlyBalance(AccountBook book, YearMonth month) {
        return Math.subtractExact(
            getMonthlyIncome(book, month),
            getMonthlyExpense(book, month)
        );
    }

    // 카테고리별 지출 합계 계산
    public Map<String, Long> getCategoryExpense(
            AccountBook book, YearMonth month) {

        Map<String, Long> result = new TreeMap<>();

        for (Transaction t : book.getAllTransactions()) {
            if (YearMonth.from(t.getDate()).equals(month)
                    && t.getType().equals("EXPENSE")) {

                String category = t.getCategory();
                long oldValue = result.getOrDefault(category, 0L);

                result.put(category,
                    Math.addExact(oldValue, t.getAmount()));
            }
        }

        return result;
    }

    // 전체 기간의 수입과 지출 차이 계산
    public long getTotalBalance(AccountBook book) {
        long balance = 0;

        for (Transaction t : book.getAllTransactions()) {
            if (t.getType().equals("INCOME"))
                balance = Math.addExact(balance, t.getAmount());
            else
                balance = Math.subtractExact(balance, t.getAmount());
        }

        return balance;
    }
}
