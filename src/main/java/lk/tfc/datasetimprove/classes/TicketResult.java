/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lk.tfc.datasetimprove.classes;

/**
 *
 * @author Ewis
 */
public class TicketResult {
    private String testNo;
    private String ticketNo;
    private String letter;
    private int fourNosLet;
    private int fourNos;
    private int threeNosLet;
    private int threeNos;
    private int twoNosLet;
    private int twoNos;
    private int oneNoLet;
    private int oneNo;

    // Constructor
    public TicketResult(String testNo, String ticketNo, String letter,
                      int fourNosLet, int fourNos, int threeNosLet, int threeNos,
                      int twoNosLet, int twoNos, int oneNoLet, int oneNo) {
        this.testNo = testNo;
        this.ticketNo = ticketNo;
        this.letter = letter;
        this.fourNosLet = fourNosLet;
        this.fourNos = fourNos;
        this.threeNosLet = threeNosLet;
        this.threeNos = threeNos;
        this.twoNosLet = twoNosLet;
        this.twoNos = twoNos;
        this.oneNoLet = oneNoLet;
        this.oneNo = oneNo;
    }

    // Getters & Setters
    public String getTestNo() {
        return testNo;
    }

    public void setTestNo(String testNo) {
        this.testNo = testNo;
    }

    public String getTicketNo() {
        return ticketNo;
    }

    public void setTicketNo(String ticketNo) {
        this.ticketNo = ticketNo;
    }

    public String getLetter() {
        return letter;
    }

    public void setLetter(String letter) {
        this.letter = letter;
    }

    public int getFourNosLet() {
        return fourNosLet;
    }

    public void setFourNosLet(int fourNosLet) {
        this.fourNosLet = fourNosLet;
    }

    public int getFourNos() {
        return fourNos;
    }

    public void setFourNos(int fourNos) {
        this.fourNos = fourNos;
    }

    public int getThreeNosLet() {
        return threeNosLet;
    }

    public void setThreeNosLet(int threeNosLet) {
        this.threeNosLet = threeNosLet;
    }

    public int getThreeNos() {
        return threeNos;
    }

    public void setThreeNos(int threeNos) {
        this.threeNos = threeNos;
    }

    public int getTwoNosLet() {
        return twoNosLet;
    }

    public void setTwoNosLet(int twoNosLet) {
        this.twoNosLet = twoNosLet;
    }

    public int getTwoNos() {
        return twoNos;
    }

    public void setTwoNos(int twoNos) {
        this.twoNos = twoNos;
    }

    public int getOneNoLet() {
        return oneNoLet;
    }

    public void setOneNoLet(int oneNoLet) {
        this.oneNoLet = oneNoLet;
    }

    public int getOneNo() {
        return oneNo;
    }

    public void setOneNo(int oneNo) {
        this.oneNo = oneNo;
    }
}
