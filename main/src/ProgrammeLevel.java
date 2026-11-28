public enum ProgrammeLevel {

    UNDERGRADUATE(4),
    POSTGRADUATE(1);

    private final int duration;

    ProgrammeLevel(int duration){
        this.duration = duration;
    }

    public int getDuration(){
        return duration;
    }


}
