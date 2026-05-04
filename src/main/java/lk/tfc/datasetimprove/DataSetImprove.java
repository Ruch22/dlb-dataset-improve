/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package lk.tfc.datasetimprove;

import lk.tfc.datasetimprove.classes.Test;

/**
 *
 * @author Ewis
 */
public class DataSetImprove {

    public static void main(String[] args) {
        Test imp = new Test();
        String basePath = "E:\\Developments\\Lottery\\Dataset Improvement";
        int balls = 75;
        int samples = 4;
        
        int bucketSize = 100;
        long timestamp = System.currentTimeMillis();
        int testcount = 1000;
        
        imp.generateCombinations(basePath, balls, samples, bucketSize, timestamp, testcount);
        
        //imp.jumbleBy3NumLetter("E:\\Developments\\Lottery\\Dataset Improvement\\KP_NUMBER_WITH_LETTER_2.txt",
        //        "E:\\Developments\\Lottery\\Dataset Improvement\\Output\\KP_NUMBER_WITH_LETTER_2_SHUFFLE_" + System.currentTimeMillis() + ".txt", 1000, true, System.currentTimeMillis());
        //imp.checkKP(100, "KP_NUMBER_WITH_LETTER_2");
        //imp.generateKPChartReport("E:\\Developments\\Lottery\\Dataset Improvement\\Output\\KP_NUMBER_WITH_LETTER_2 log 20250912 113820.txt");
    }
}
