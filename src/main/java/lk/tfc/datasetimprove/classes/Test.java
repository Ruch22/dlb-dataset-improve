/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lk.tfc.datasetimprove.classes;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JRResultSetDataSource;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperPrintManager;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.engine.export.JRPrintServiceExporter;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;
import net.sf.jasperreports.view.JasperViewer;

/**
 *
 * @author Ewis
 */
public class Test {
    public void generateCombinations(String basePath, int balls, int samples, int shuffleRange, long shuffleseed, int testCount){
        try{
            List<int[]> combinations = new ArrayList<>();
            int[] combo = new int[samples];
            String number = "";
            String numberFile = basePath + "\\KP_NUMBER_ONLY.txt";
            String numberLetFile = "";
            String numberLetShuffleFile = "";
            
            String testDrawResultFile = basePath + "\\KP_NUMBER_WITH_LETTERS_SHUFFLE_TEST_DRAW_RESULT " + shuffleseed + ".txt";
            String testDrawResultReport = basePath + "\\KP_NUMBER_WITH_LETTERS_SHUFFLE " + shuffleseed + ".pdf";
            
            FileOutputStream fos = new FileOutputStream(numberFile);

            combine(combinations, combo, 1, balls, 0, samples);

            System.out.println("Total combinations: " + combinations.size());
            System.out.println("Generating combinations...");

            for (int i = 0; i < combinations.size(); i++) {
                int[] c = combinations.get(i);
                number = String.format("%02d %02d %02d %02d", c[0], c[1], c[2], c[3]);
                //System.out.println(number);
                fos.write((number + "\n").getBytes());
            }
            
            System.out.println("Number generation finished...");
            
            char[] letters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ".toCharArray();
            
            for (int i = 0; i < 26; i++) {
                System.out.println("SET_" + String.valueOf(i+1));
                
                numberLetFile = basePath + "\\KP_NUMBER_WITH_LETTERS_" + String.valueOf(i+1) + ".txt";
                numberLetShuffleFile = basePath + "\\KP_NUMBER_WITH_LETTERS_SHUFFLE_ " + String.valueOf(i+1) + ".txt";
                
                addLettersToCombinationsWithMatching3Nos(letters, numberFile, numberLetFile);
                jumbleBy3NumLetter(numberLetFile, numberLetShuffleFile, shuffleRange, true, shuffleseed);
                
                //-------------Insert to DB--------------//
                //addToDb(numberLetShuffleFile, String.valueOf(i+1));
                
                //-------------Test Draws & Test Reports--------------//
                //checkPrizeDistribution(testCount, numberLetShuffleFile, testDrawResultFile);
                //generatePrizeDistributionChartReport(testDrawResultFile, testDrawResultReport);
                
                
                char first = letters[0];
                System.arraycopy(letters, 1, letters, 0, letters.length - 1);
                letters[letters.length - 1] = first;
            }
            
        }
        catch(Exception e){
            e.printStackTrace();
        }
    }
    
    public static void addLettersToCombinations(String numberFile, String numberLetterFile) {
        char[] letters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ".toCharArray();
        int letterIndex = 0;

        try{
            BufferedReader br = Files.newBufferedReader(Paths.get(numberFile));
            FileOutputStream fos = new FileOutputStream(numberLetterFile);

            String line;
            while ((line = br.readLine()) != null) {
                char letter = letters[letterIndex % letters.length]; // cycle through A-Z
                fos.write((line + " " + letter + "\n").getBytes());
                letterIndex++;
            }

            System.out.println("Number + Letter Writing Finished.!");
        }
        catch(Exception e){
            e.printStackTrace();
        }
    }
    
    public void addLettersToCombinationsWithMatching3Nos(char[] letters, String numberFile, String numberLetterFile) {
        Map<String, int[]> threeNumberLetterCounts = new HashMap<>(); 

        try{
            System.out.println("Assigning letters with matching 3Nos + Letter count...");
            
            BufferedReader br = Files.newBufferedReader(Paths.get(numberFile));
            FileOutputStream fos = new FileOutputStream(numberLetterFile);

            String line;
            while ((line = br.readLine()) != null) {
                String[] numsStr = line.split(" ");
                int[] nums = Arrays.stream(numsStr).mapToInt(Integer::parseInt).toArray();

                // Generate all 4 combinations of 3 numbers from 4-number combination
                List<String> threeCombos = new ArrayList<>();
                for (int i = 0; i < 4; i++) {
                    int[] three = new int[3];
                    int idx = 0;
                    for (int j = 0; j < 4; j++) {
                        if (j != i) {
                            three[idx++] = nums[j];
                        }
                    }
                    Arrays.sort(three);
                    String key = String.format("%02d-%02d-%02d", three[0], three[1], three[2]);
                    threeCombos.add(key);
                    threeNumberLetterCounts.putIfAbsent(key, new int[26]);
                }

                // Find the letter with minimum total count across all 3-number subsets
                int minTotal = Integer.MAX_VALUE;
                int chosenLetterIndex = 0;
                for (int l = 0; l < letters.length; l++) {
                    int total = 0;
                    for (String key : threeCombos) {
                        total += threeNumberLetterCounts.get(key)[l];
                    }
                    if (total < minTotal) {
                        minTotal = total;
                        chosenLetterIndex = l;
                    }
                }

                // Assign chosen letter and update counts
                char assignedLetter = letters[chosenLetterIndex];
                for (String key : threeCombos) {
                    threeNumberLetterCounts.get(key)[chosenLetterIndex]++;
                }

                // Write to output file
                String outLine = String.format("%s %c", line, assignedLetter);
                fos.write((outLine + "\n").getBytes());
            }

            System.out.println("Assigned letters with matching 3Nos + Letter count...");
        }
        catch(Exception e){
            e.printStackTrace();
        }
    }
    
    private static void combine(List<int[]> combinations, int[] combo, int start, int n, int index, int k) {
        if (index == k) {
            combinations.add(combo.clone());
            return;
        }
        for (int i = start; i <= n - (k - index) + 1; i++) {
            combo[index] = i;
            combine(combinations, combo, i + 1, n, index + 1, k);
        }
    }
    
    public void jumbleBy3NumLetter(String inputFile, String outputFile, int ranges, boolean shuffleBuckets, long seed){
        try{
            System.out.println("Shuffling ticket numbers with each " + ranges + " buckets...");
            
            // Map: (3numGroup, Letter) -> list of lines
            Map<String, List<String>> groupMap = new HashMap<>();

            // Read the input file
            try (BufferedReader br = Files.newBufferedReader(Paths.get(inputFile))) {
                String line;
                while ((line = br.readLine()) != null) {
                    line = line.trim();
                    if (line.isEmpty()) continue;

                    String[] parts = line.split("\\s+");
                    if (parts.length < 5) continue; // Must have 4 numbers + letter

                    String groupKey = parts[0] + "-" + parts[1] + "-" + parts[2]; // first 3 numbers
                    String letter = parts[4]; // letter at the end

                    String mapKey = groupKey + "_" + letter;
                    groupMap.computeIfAbsent(mapKey, k -> new ArrayList<>()).add(line);
                }
            }

            // Prepare buckets
            List<List<String>> buckets = new ArrayList<>(ranges);
            for (int i = 0; i < ranges; i++) buckets.add(new ArrayList<>());

            Random rnd = new Random(seed);

            // Distribute each group evenly across buckets with leftovers rotated
            for (Map.Entry<String, List<String>> entry : groupMap.entrySet()) {
                List<String> rows = entry.getValue();
                Collections.shuffle(rows, rnd);

                int bucketIndex = 0;
                for (String row : rows) {
                    buckets.get(bucketIndex).add(row);
                    bucketIndex = (bucketIndex + 1) % ranges; // rotate across all buckets
                }
            }

            // Optional shuffle inside each bucket
            if (shuffleBuckets) {
                for (List<String> bucket : buckets) {
                    Collections.shuffle(bucket, rnd);
                }
            }

            int i = 0;
            
            // Write buckets sequentially into output file
            try (BufferedWriter bw = Files.newBufferedWriter(Paths.get(outputFile))) {
                for (List<String> bucket : buckets) {
                    for (String linef : bucket) {
                        i++;
                        //bw.write(String.valueOf(i) + "	" + linef);
                        bw.write(linef);
                        bw.newLine();
                    }
                }
            }  

            System.out.println("Shuffled ticket numbers with each bucket...");

//            // Print quick stats for first bucket
//            Map<String, Integer> check = new TreeMap<>();
//            for (String s : buckets.get(0)) {
//                String[] parts = s.split("\\s+");
//                if (parts.length < 5) continue;
//                String key = parts[0] + "-" + parts[1] + "-" + parts[2] + "_" + parts[4];
//                check.put(key, check.getOrDefault(key, 0) + 1);
//            }
//            System.out.println("Sample counts in first bucket: " + check);
        }
        catch(Exception e){
            e.printStackTrace();
        }
    }
    
    public void checkPrizeDistribution(int testCount, String flDtPath, String outFile){
        try {
            System.out.println("Conducting " + testCount + " test draws...");
            
            String[] engLets = {"A","B","C","D","E","F","G","H","I","J","K","L","M",
                                        "N","O","P","Q","R","S","T","U","V","W","X","Y","Z"};
            
            String out = "";
            int lineCount = 0;
            
            BufferedReader reader = new BufferedReader(new FileReader(flDtPath));
            while (reader.readLine() != null) {
                lineCount++;
            }
            
            FileOutputStream fos = new FileOutputStream(outFile, true);
            
            System.out.println("Total Lines : " + lineCount);
                
            out = "Test No" + "	" + "Ticket No" + "	" + "Letter" + "	" + "4Nos+Let" + "	" + 
                            "4Nos" + "	" + "3Nos+Let" + "	" + "3Nos" + "	" + "2Nos+Let" + "	" + 
                            "2Nos" + "	" + "1No+Let" + "	" + "1No";
            System.out.println(out);
            fos.write((out + "\n").getBytes());
            
            for(int i = 0; i < testCount; i++){
                String testNo = (i + 1) + "/" + testCount;
                //System.out.println("Test No : " + testNo);
                //getting random line no
                Random random = new Random();
                int randLineNo = random.nextInt(lineCount + 1);
                //System.out.println("Random Line No : " + randLineNo);
                            
                List<String> allLines = new ArrayList<>();
                try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(flDtPath), "UTF-8"))) {
                    String rlData;
                    while ((rlData = br.readLine()) != null) {
                        allLines.add(rlData);
                    }
                }
                
                //getting specific data line
                String randTicket = allLines.get(randLineNo - 1);
                System.out.println("Line : " + randLineNo + " Ticket : " + randTicket);
                
                String no1 = "";
                String no2 = "";
                String no3 = "";
                String no4 = "";
                String engLet = "";
                
                if(randTicket != ""){
                    no1 = randTicket.split(" ")[0];
                    no2 = randTicket.split(" ")[1];
                    no3 = randTicket.split(" ")[2];
                    no4 = randTicket.split(" ")[3];

//                    no1 = "01";
//                    no2 = "19";
//                    no3 = "44";
//                    no4 = "63";
                }

                String winNo = no1 + "-" + no2 + "-" + no3 + "-" + no4;

                List<String> winTickets = new ArrayList<>();

                String winTicket = no1 + "-" + no2 + "-" + no3 + "-" + no4;
                
                String[] win3Nos = {no1 + "-" + no2 + "-" + no3,
                    no1 + "-" + no2 + "-" + no4,
                    no1 + "-" + no3 + "-" + no4,
                    no2 + "-" + no3 + "-" + no4};

                String[] win2Nos = {no1 + "-" + no2,
                    no1 + "-" + no3,
                    no1 + "-" + no4,
                    no2 + "-" + no3,
                    no2 + "-" + no4,
                    no3 + "-" + no4};

                String[] win1Nos = {no1, no2, no3, no4};

                for(int l = 0; l < engLets.length; l++) { 
                    int rdCnt = 0;
                    int cnt4LetMatch = 0;
                    int cnt4Match = 0;
                    int cnt3LetMatch = 0;
                    int cnt3Match = 0;
                    int cnt2LetMatch = 0;
                    int cnt2Match = 0;
                    int cnt1LetMatch = 0;
                    int cnt1Match = 0;
                
                    engLet = engLets[l];
                    
                    //System.out.println("Letter : " + engLet);
                    //System.out.println("Matching with : " + winNo + "-" + engLet);
                    
                    for (String rlData : allLines) {
                        rdCnt++;
                        String[] rlPrintP = rlData.split(" ");
                        String rlNo1 = rlPrintP[0];
                        String rlNo2 = rlPrintP[1];
                        String rlNo3 = rlPrintP[2];
                        String rlNo4 = rlPrintP[3];
                        String rlLet = rlPrintP[4];
                        
                        String rlTicket = rlNo1 + "-" + rlNo2 + "-" + rlNo3 + "-" + rlNo4;

                        String[] rl3Nos = {rlNo1 + "-" + rlNo2 + "-" + rlNo3,
                            rlNo1 + "-" + rlNo2 + "-" + rlNo4,
                            rlNo1 + "-" + rlNo3 + "-" + rlNo4,
                            rlNo2 + "-" + rlNo3 + "-" + rlNo4};

                        String[] rl2Nos = {rlNo1 + "-" + rlNo2,
                            rlNo1 + "-" + rlNo3,
                            rlNo1 + "-" + rlNo4,
                            rlNo2 + "-" + rlNo3,
                            rlNo2 + "-" + rlNo4,
                            rlNo3 + "-" + rlNo4};

                        String[] rl1Nos = {rlNo1, rlNo2, rlNo3, rlNo4};
                        
                        if ((rlTicket + "-" + rlLet).equalsIgnoreCase(winTicket + "-" + engLet)) {
                            cnt4LetMatch++;
                        }
                        else if ((rlTicket).equalsIgnoreCase(winTicket)) {
                            cnt4Match++;
                        }
                        
                        for (String t3nos : rl3Nos) {
                            for (String m3nos : win3Nos) {
                                if ((t3nos + "-" + rlLet).equals(m3nos + "-" + engLet)) {//checking 3nos + letter
                                    cnt3LetMatch++;
                                    break;
                                } else if (t3nos.equals(m3nos)) {//checking 3nos
                                    cnt3Match++;
                                    break;
                                }
                            }
                        }
                        
                        for (String t2nos : rl2Nos) {
                            for (String m2nos : win2Nos) {
                                if ((t2nos + "-" + rlLet).equals(m2nos + "-" + engLet)) {//checking 2nos + letter
                                    cnt2LetMatch++;
                                    break;
                                } else if (t2nos.equals(m2nos)) {//checking 2nos
                                    cnt2Match++;
                                    break;
                                }
                            }
                        }
                        
                        for (String t1nos : rl1Nos) {
                            for (String m1nos : win1Nos) {
                                if ((t1nos + "-" + rlLet).equals(m1nos + "-" + engLet)) {//checking 1nos + letter
                                    cnt1LetMatch++;
                                    break;
                                } else if (t1nos.equals(m1nos)) {//checking 1nos
                                    cnt1Match++;
                                    break;
                                }
                            }
                        }
                        
                    }
                    
//                    System.out.println("4 Nos Let : " + cnt4LetMatch);
//                    System.out.println("4 Nos : " + cnt4Match);
//                    System.out.println("3 Nos Let : " + cnt3LetMatch);
//                    System.out.println("3 Nos : " + cnt3Match);
//                    System.out.println("2 Nos Let : " + cnt2LetMatch);
//                    System.out.println("2 Nos : " + cnt2Match);
//                    System.out.println("1 Nos Let : " + cnt1LetMatch);
//                    System.out.println("1 Nos : " + cnt1Match);

                    out = testNo + "	" + winNo + "	" + engLet + "	" + cnt4LetMatch + "	" + 
                            cnt4Match + "	" + cnt3LetMatch + "	" + cnt3Match + "	" + cnt2LetMatch + "	" + 
                            cnt2Match + "	" + cnt1LetMatch + "	" + cnt1Match;
                    System.out.println(out);
                    fos.write((out + "\n").getBytes());
                }
            }
            
            System.out.println("Conducted " + testCount + " test draws...");

        } catch (Exception e) {
            e.printStackTrace();
            System.out.println(e.getMessage());
        }
    }
    
    public void generatePrizeDistributionChartReport(String fileName, String reportPath){
        try{
            System.out.println("Generating test draw chart report...");
            
            List<TicketResult> ticketResult = new ArrayList<>();
            
            BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(fileName), "UTF-8"));
            String rlData;
            int i =0;
            while ((rlData = br.readLine()) != null) {
                i++;
                if(i > 1){
                    System.out.println(rlData);
                    String testNo = rlData.split("	")[0];
                    String ticketNo = rlData.split("	")[1];
                    String letter = rlData.split("	")[2];
                    int cnt4nosLet = Integer.parseInt(rlData.split("	")[3]);
                    int cnt4nos = Integer.parseInt(rlData.split("	")[4]);
                    int cnt3nosLet = Integer.parseInt(rlData.split("	")[5]);
                    int cnt3nos = Integer.parseInt(rlData.split("	")[6]);
                    int cnt2nosLet = Integer.parseInt(rlData.split("	")[7]);
                    int cnt2nos = Integer.parseInt(rlData.split("	")[8]);
                    int cnt1nosLet = Integer.parseInt(rlData.split("	")[9]);
                    int cnt1no = Integer.parseInt(rlData.split("	")[10]);

                    ticketResult.add(new TicketResult(testNo, ticketNo, letter, cnt4nosLet, cnt4nos, cnt3nosLet, cnt3nos, cnt2nosLet, cnt2nos, cnt1nosLet, cnt1no));
                }
            }
            
            InputStream reportStream = getClass().getResourceAsStream("/reports/TicketResultChart.jrxml");
            JasperReport jasperReport = JasperCompileManager.compileReport(reportStream);
            JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(ticketResult);

            Map<String, Object> parameters = new HashMap<>();
            parameters.put("ReportTitle", "Ticket Results Report");

            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, dataSource);
            JasperViewer.viewReport(jasperPrint, false);

            JasperExportManager.exportReportToPdfFile(jasperPrint, reportPath);
            
            System.out.println("Generated test draw chart report...");
        }
        catch(Exception e){
            e.printStackTrace();
        }
    }
    
    public void addToDb(String fileName, String table){
        Connection c = null;
        BufferedReader br = null;
        PreparedStatement insertStmt = null;
        Statement deleteStmt = null;
            
        try{
            c = DbConfig.getConnection();
            br = Files.newBufferedReader(Paths.get(fileName));
            
            String line;
            int i = 0;
            
            if(table.length() == 1){
                table = "0" + table;
            }
            
            String tbName = "nd_" + table;
            
            System.out.println("Deleting table data of " + tbName);
            deleteStmt = c.createStatement();
            deleteStmt.executeUpdate("TRUNCATE TABLE " + tbName);
            
            System.out.println("Inserting data to table " + tbName);
            String insertSQL = "INSERT INTO " + tbName + " VALUES (?, ?)";
            insertStmt = c.prepareStatement(insertSQL);
                                    
            while ((line = br.readLine()) != null) {
                insertStmt.setInt(1, i);      // first column (index)
                insertStmt.setString(2, line); // second column (file content)

                insertStmt.addBatch(); // batch for performance
                i++;

                // Optional: execute batch every 100000 rows
                if (i % 100000 == 0) {
                    System.out.println(String.valueOf(i));
                    insertStmt.executeBatch();
                }
            }

            System.out.println(String.valueOf(i));
            insertStmt.executeBatch();
            
            System.out.println("Data inserted successfully to table " + tbName + "!");
        }
        catch(Exception e){
            e.printStackTrace();
        }
    }
}
