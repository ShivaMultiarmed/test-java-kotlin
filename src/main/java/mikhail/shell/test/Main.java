record Point(float x, float y, float z) {
    public Point() {
        this(0, 0, 0);
    }
}

void main(String[] args) {
    final Point p = new Point(12, 56, 23);
    System.out.println(p);
    System.out.println("hey");
}