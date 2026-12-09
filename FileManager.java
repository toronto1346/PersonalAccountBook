import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// CSV 파일 저장 및 불러오기 클래스
public class FileManager {
    private final Path filePath;

    // 저장할 파일 이름 설정
    public FileManager(String fileName) {
        filePath = Paths.get(fileName);
    }

    // CSV 필드의 특수문자 처리
    private String escape(String value) {
        if (value.contains(",") || value.contains("\"")
                || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    // CSV 한 줄을 필드별로 분리
    private List<String> parseCSV(String line) throws IOException {
        ArrayList<String> result = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean quoted = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);

            if (c == '"') {
                if (quoted && i + 1 < line.length()
                        && line.charAt(i + 1) == '"') {
                    field.append('"');
                    i++;
                } else {
                    quoted = !quoted;
                }
            } else if (c == ',' && !quoted) {
                result.add(field.toString());
                field.setLength(0);
            } else {
                field.append(c);
            }
        }

        if (quoted)
            throw new IOException("CSV 따옴표 형식 오류");

        result.add(field.toString());
        return result;
    }

    // 거래 내역을 CSV 파일에 저장
    public void saveToFile(AccountBook book) throws IOException {
        Path absolute = filePath.toAbsolutePath();
        Path parent = absolute.getParent();

        Path temp = Files.createTempFile(
            parent, "accountbook_", ".tmp"
        );

        try {
            try (BufferedWriter writer = Files.newBufferedWriter(
                    temp, StandardCharsets.UTF_8)) {

                writer.write("id,date,type,amount,category,memo");
                writer.newLine();

                // 거래 목록을 한 줄씩 저장
                for (Transaction t : book.getAllTransactions()) {
                    String line = t.getId() + ","
                        + t.getDate() + ","
                        + t.getType() + ","
                        + t.getAmount() + ","
                        + escape(t.getCategory()) + ","
                        + escape(t.getMemo());

                    writer.write(line);
                    writer.newLine();
                }
            }

            // 임시 파일을 최종 CSV 파일로 교체
            try {
                Files.move(temp, absolute,
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, absolute,
                    StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    // 기존 CSV 파일에서 거래 내역 복구
    public AccountBook loadFromFile() throws IOException {
        AccountBook book = new AccountBook();

        // 처음 실행해서 파일이 없으면 빈 가계부 반환
        if (!Files.exists(filePath))
            return book;

        try (BufferedReader reader = Files.newBufferedReader(
                filePath, StandardCharsets.UTF_8)) {

            String line = reader.readLine();

            if (!"id,date,type,amount,category,memo".equals(line))
                throw new IOException("CSV 파일 헤더 오류");

            int lineNumber = 1;

            // 파일에서 거래 정보를 한 줄씩 읽기
            while ((line = reader.readLine()) != null) {
                lineNumber++;

                try {
                    List<String> fields = parseCSV(line);

                    if (fields.size() != 6)
                        throw new IllegalArgumentException("필드 개수 오류");

                    int id = Integer.parseInt(fields.get(0));
                    if (id <= 0 || id == Integer.MAX_VALUE)
                        throw new IllegalArgumentException("거래 번호 오류");

                    LocalDate date = LocalDate.parse(fields.get(1));
                    String type = fields.get(2);
                    long amount = Long.parseLong(fields.get(3));
                    String category = fields.get(4);
                    String memo = fields.get(5);

                    Transaction t = new Transaction(
                        id, date, type, amount, category, memo
                    );
                    book.addLoadedTransaction(t);

                } catch (IllegalArgumentException e) {
                    throw new IOException(
                        lineNumber + "행 데이터 오류: " + e.getMessage(), e
                    );
                }
            }
        }
        return book;
    }
}
