

   public static void main() {

       System.out.println("----------OKUL KAYIT SİSTEMİ----------");
       Scanner scan = new Scanner(System.in);

       System.out.println("öğrenci kayıt=1");
       System.out.println("öğretmen kayıt=2");
       System.out.println("kayıt sorgu=3");
       System.out.println("randevu işlemleri=4");
       System.out.print("işlem seçiniz=");
       int sayi = scan.nextInt();
       switch(sayi){
           case 1 :islem1();break;
           case 2 :islem2();break;
           case 3: islem3();break;
           case 4: islem4();break;
           default:
               System.out.println("Bu sayıya atanmış bir işlem bulunmamaktadır");
       }

    }

   private static void islem1(){


   }
   private static void islem2(){


  }
   private static void islem3(){


}
 private static void islem4(){
    Scanner oku = new Scanner(System.in);
     System.out.println("randevu al=1");
     System.out.println("randevu saati belirle=2");
             int sayi2;
             System.out.print("işlem seçiniz=");
     sayi2 = oku.nextInt();
     switch(sayi2){
         case 1: islem5();break;
         case 2: islem6();break;
         default:
             System.out.println("Bu sayıya atanmış bir işlem bulunmamaktadır");

     }


 }
 private static void islem5(){

 }
    private static void islem6(){


    }