package cn.oyzh.fx.db.data.file;

import cn.oyzh.common.util.StringUtil;
import cn.oyzh.fx.db.data.dto.DBDataImportConfig;
import cn.oyzh.store.file.CsvFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import java.io.File;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * 基于 Apache Commons CSV 的数据库数据导入读取器。
 *
 * <p>列索引和数据起始索引均沿用原有配置，以 CSV 记录序号从 0 开始计算。
 * CSV 引擎来自 {@link CsvFormat}，与 base-store 共用同一套实现。</p>
 *
 * @author oyzh
 * @since 2026-09-07
 */
public class DBDataCsvTypeFileReader extends DBDataTypeFileReader {

    /**
     * CSV 解析器
     */
    private final CSVParser parser;

    /**
     * CSV 记录迭代器
     */
    private final Iterator<CSVRecord> records;

    /**
     * 字段列表
     */
    private List<String> columns;

    /**
     * 下一条数据记录的索引
     */
    private int nextRecordIndex;

    /**
     * 构造 CSV 文件读取器。
     *
     * @param file   待读取文件
     * @param config 导入配置
     * @throws IOException IO 异常
     */
    public DBDataCsvTypeFileReader(File file, DBDataImportConfig config) throws IOException {
        this(file, config, detectFieldSeparator(file, config));
    }

    /**
     * 构造定界文本文件读取器。
     *
     * @param file           待读取文件
     * @param config         导入配置
     * @param fieldSeparator 字段分隔符
     * @throws IOException IO 异常
     */
    protected DBDataCsvTypeFileReader(File file, DBDataImportConfig config, String fieldSeparator) throws IOException {
        super(file);
        Charset charset = Charset.forName(config.getCharset());
        Reader reader = Files.newBufferedReader(file.toPath(), charset);
        boolean initialized = false;
        CSVParser csvParser = null;
        try {
            csvParser = CsvFormat.create(fieldSeparator, config.getTxtIdentifier(), config.getRecordSeparator()).parse(reader);
            this.parser = csvParser;
            this.records = csvParser.iterator();
            this.init(config);
            initialized = true;
        } finally {
            if (!initialized) {
                if (csvParser != null) {
                    csvParser.close();
                } else {
                    reader.close();
                }
            }
        }
    }

    /**
     * 读取列名并定位到数据起始位置。
     *
     * @param config 导入配置
     * @throws IOException IO 异常或 CSV 内容不符合配置
     */
    private void init(DBDataImportConfig config) throws IOException {
        this.skipTo(config.getColumnIndex());
        if (!this.records.hasNext()) {
            throw new IOException("No column name record at index " + config.getColumnIndex() + " in the CSV file");
        }
        CSVRecord header = this.records.next();
        this.nextRecordIndex++;
        List<String> names = new ArrayList<>(header.size());
        for (String name : header) {
            names.add(name);
        }
        this.columns = Collections.unmodifiableList(names);
        // dataRowStarts 为 1 基，此处换算为 0 基记录序号
        Integer dataRowStarts = config.getDataRowStarts();
        if (dataRowStarts != null) {
            this.skipTo(dataRowStarts - 1);
        }
    }

    /**
     * 将迭代器定位到指定记录索引。
     *
     * @param recordIndex 记录索引
     * @throws IOException IO 异常
     */
    private void skipTo(int recordIndex) throws IOException {
        while (this.nextRecordIndex < recordIndex) {
            if (!this.records.hasNext()) {
                throw new IOException("No record at index " + recordIndex + " in the CSV file");
            }
            this.records.next();
            this.nextRecordIndex++;
        }
    }

    @Override
    public Map<String, Object> readRecord() throws IOException {
        if (!this.records.hasNext()) {
            return null;
        }
        CSVRecord record = this.records.next();
        this.nextRecordIndex++;
        if (record.size() != this.columns.size()) {
            throw new IOException("CSV record " + record.getRecordNumber() + " contains " + record.size()
                    + " fields, but the header contains " + this.columns.size() + " fields");
        }
        Map<String, Object> object = new HashMap<>();
        for (int index = 0; index < this.columns.size(); index++) {
            object.put(this.columns.get(index), record.get(index));
        }
        return object;
    }

    @Override
    public void close() throws IOException {
        this.parser.close();
        this.columns = null;
    }

    /**
     * CSV 文件头自动识别常见分隔符，兼容历史导出的逗号 CSV。
     * TXT 读取器仍使用显式配置的分隔符。
     *
     * @param file 文件
     * @param config 配置
     */
    private static String detectFieldSeparator(File file, DBDataImportConfig config)
            throws IOException {
        String configured = config.getFieldSeparator();
        Path path = file.toPath();
        String header;
        try (Reader reader = Files.newBufferedReader(
                path, Charset.forName(config.getCharset()))) {
            header = readHeader(reader);
        }
        if (header == null) {
            return configured;
        }
        String detected = configured;
        int maxCount = countUnquoted(header, configured, config.getTxtIdentifier());
        for (String candidate : List.of(",", ";", "\t")) {
            if (candidate.equals(configured)) {
                continue;
            }
            int count = countUnquoted(header, candidate, config.getTxtIdentifier());
            if (count > maxCount) {
                detected = candidate;
                maxCount = count;
            }
        }
        return detected;
    }

    /**
     * 读取头信息
     *
     * @param reader 读取器
     * @return 结果字符串
     * @throws IOException 异常
     */
    private static String readHeader(Reader reader) throws IOException {
        StringBuilder header = new StringBuilder();
        int value;
        while ((value = reader.read()) >= 0) {
            char character = (char) value;
            if (character == '\r' || character == '\n') {
                break;
            }
            header.append(character);
        }
        return StringUtil.isEmpty(header) ? null : header.toString();
    }

    /**
     * 统计Unquoted
     *
     * @param value 值
     * @param delimiter 分隔符
     * @param quoteValue quote值
     * @return 处理结果
     */
    private static int countUnquoted(String value, String delimiter, String quoteValue) {
        if (delimiter == null || delimiter.isEmpty()) {
            return 0;
        }
        char delimiterChar = delimiter.charAt(0);
        char quote = quoteValue == null || quoteValue.isEmpty() ? 0 : quoteValue.charAt(0);
        int count = 0;
        boolean quoted = false;
        for (int index = 0; index < value.length(); index++) {
            char character = value.charAt(index);
            if (quote != 0 && character == quote) {
                if (quoted && index + 1 < value.length()
                        && value.charAt(index + 1) == quote) {
                    index++;
                } else {
                    quoted = !quoted;
                }
            } else if (!quoted && character == delimiterChar) {
                count++;
            }
        }
        return count;
    }
}
