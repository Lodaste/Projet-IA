import Syntaxe.BaseRegle.BaseRegle0PLUS;

public class App 
{
    public static void main(String[] args) throws Exception 
    {
        System.out.println("\n\n---Base de règles 0+ créée---\n\n");
        BaseRegle0PLUS baseRegles = new BaseRegle0PLUS(
            CreationBaseRegles.creerBaseRegles(CreationBaseRegles.cheminBaseParDefaut())
        );
        System.out.println(baseRegles);
    }
}


