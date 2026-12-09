import java.time.LocalDate;

// 수입과 지출 정보를 저장하는 클래스
public class Transaction {
    private final int id;
    private LocalDate date;
    private String type;
    private long amount;
    private String category;
    private String memo;

    // 거래 정보를 초기화하는 생성자
    public Transaction(int id, LocalDate date, String type,
                       long amount, String category, String memo) {
        this.id = id;
        setDate(date);
        setType(type);
        setAmount(amount);
        setCategory(category);
        setMemo(memo);
    }

    // 거래 정보 반환 메소드
    public int getId() { return id; }
    public LocalDate getDate() { return date; }
    public String getType() { return type; }
    public long getAmount() { return amount; }
    public String getCategory() { return category; }
    public String getMemo() { return memo; }

    // 거래 날짜 변경
    public void setDate(LocalDate date) {
        if (date == null)
            throw new IllegalArgumentException("날짜가 없습니다.");
        this.date = date;
    }

    // 거래 유형 변경
    public void setType(String type) {
        if (!"INCOME".equals(type) && !"EXPENSE".equals(type))
            throw new IllegalArgumentException("잘못된 거래 유형입니다.");
        this.type = type;
    }

    // 금액은 양수만 허용
    public void setAmount(long amount) {
        if (amount <= 0)
            throw new IllegalArgumentException("금액은 0보다 커야 합니다.");
        this.amount = amount;
    }

    // 카테고리 변경
    public void setCategory(String category) {
        if (category == null || category.trim().isEmpty())
            throw new IllegalArgumentException("카테고리가 비어 있습니다.");
        this.category = category.trim();
    }

    // 거래 내용 변경
    public void setMemo(String memo) {
        if (memo == null)
            throw new IllegalArgumentException("내용이 없습니다.");
        this.memo = memo;
    }

    // 거래 정보 출력
    @Override
    public String toString() {
        String typeName = type.equals("INCOME") ? "수입" : "지출";

        return String.format(
            "%d | %s | %s | %,d원 | %s | %s",
            id, date, typeName, amount, category, memo
        );
    }
}
