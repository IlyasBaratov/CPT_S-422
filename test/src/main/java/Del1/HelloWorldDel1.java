package Del1;

public class HelloWorldDel1 {

    int mInteger = 0;
    char mChar = 'c';

    public static void main(String[] args) {
        // TODO Auto-generated method stub
        int i = 0;
        System.out.println(i + "hello world");

        int j = i * 2;

        System.out.println(j + "bye");
    }

    public void something() {
        @SuppressWarnings("unused")
		int j = 0;
        @SuppressWarnings("unused")
		int mVariable = 1;

        for (int i = 0; i < 10; i++)
        {
            //run the loop for 10 times
            //add everything together
            j += i;
        }

        /* but not doing anything with it
         * for testing purposes only
         */

        // /*TODO rewrite this in
        // while () {
        // } // loop
    }
}