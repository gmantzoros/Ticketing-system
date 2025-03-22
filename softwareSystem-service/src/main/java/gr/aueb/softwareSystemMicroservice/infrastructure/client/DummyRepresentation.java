package gr.aueb.softwareSystemMicroservice.infrastructure.client;

public class DummyRepresentation {
    int number;
    String word;

    public DummyRepresentation(){}
    public DummyRepresentation(int num, String wor){
        number = num;
        word = wor;
    }

    public int getNumber() {
        return number;
    }

    public void setNumber(int number) {
        this.number = number;
    }

    public String getWord() {
        return word;
    }

    public void setWord(String word) {
        this.word = word;
    }
}
