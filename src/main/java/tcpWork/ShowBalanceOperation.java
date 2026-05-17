package tcpWork;

public class ShowBalanceOperation extends CardOperation {
    private String serNum = null;

    public ShowBalanceOperation(String serNum) {
        this.serNum = serNum;
    }

    public ShowBalanceOperation() {
        this("null");
    }

    public String getSerNum() { return serNum; }
    public void setSerNum(String serNum) { this.serNum = serNum; }
}