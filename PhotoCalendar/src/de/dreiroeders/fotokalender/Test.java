package de.dreiroeders.fotokalender;

import de.dreiroeders.io.MiRoeIoUtil;
import de.dreiroeders.workingonimages.SourceImage;

public class Test {

    public static void main(String[] args) {
        try {
            byte[] in = {};
            StringBuilder res = new StringBuilder();
            SourceImage.getBase32String(in, res);
            System.out.println(res.toString());
            in = new byte[1];
            in[0] = 0;
            SourceImage.getBase32String(in, res);
            System.out.println(res.toString());
            in[0] = -1;
            SourceImage.getBase32String(in, res);
            System.out.println(res.toString());
            in[0] = -128;
            SourceImage.getBase32String(in, res);
            System.out.println(res.toString());
            res.setLength(0);
            in = new byte[2];
            in[0] = 1;
            in[1] = -1;
            SourceImage.getBase32String(in, res);
            System.out.println(res.toString());
            res.setLength(0);
            in = new byte[3];
            in[0] = 7;
            in[1] = -1;
            in[2] = -1;
            SourceImage.getBase32String(in, res);
            System.out.println(res.toString());
            res.setLength(0);
            in = new byte[] {0,1,2,3,4};
            SourceImage.getBase32String(in, res);
            System.out.println(res.toString());
            res.setLength(0);
            in = new byte[] {-1,-1,8,-124,0};
            SourceImage.getBase32String(in, res);
            System.out.println(res.toString());
            res.setLength(0);
            for (byte iT2 = -10; iT2 > -126; --iT2) {
                res.setLength(0);
                res.append(iT2).append(" ");
                in[2] = iT2;
                SourceImage.getBase32String(in, res);
                System.out.println(res.toString());
            }
            System.out.println(SourceImage.getCacheFileName("https://www.kicker.de/"));
            System.out.println(SourceImage.getCacheFileName("https://github.com/MiRoeder"));
            System.out.println(SourceImage.getCacheFileName("https://www.facebook.com/michael.roeder.334/"));
            System.out.println(SourceImage.getCacheFileName("https://www.facebook.com/profile.php?id=100002328198518"));
            System.out.println(SourceImage.getCacheFileName("https://www.facebook.com/friends/suggestions/?profile_id=61591226777552"));
            System.out.println(SourceImage.getCacheFileName("http://www.3roeders.de/time/zeit-zeit.php5"));
            System.out.println(SourceImage.getCacheFileName("http://www.3roeders.de/time/zeit-zeit.php"));
            System.out.println(SourceImage.getCacheFileName("https://www.google.com/maps/place/SozialBank+AG/@52.5238352,13.3959951,17z/data=!3m1!4b1!4m6!3m5!1s0x47a851e73de24573:0xdb955a7c4bd968f8!8m2!3d52.523832!4d13.39857!16s%2Fg%2F1tdcfdgd?entry=ttu&g_ep=EgoyMDI2MTAyMC4wIKXMDSoASAFQAw%3D%3D"));
            System.out.println(SourceImage.getCacheFileName("https://roederfamily.de/"));
            System.out.println(SourceImage.getCacheFileName("https://upload.wikimedia.org/wikipedia/commons/4/49/New_Year_Berlin.jpg"));
            System.out.println(SourceImage.getCacheFileName("https://media.cntraveller.de/photos/67b461ca5030272ccf64ee16/16:9/w_2240,c_limit/Feenstaub%20und%20Pyrotechnik-PR-global-3.jpg"));
            System.out.println(SourceImage.getCacheFileName("http://www.3roeders.de/Feuerwerke/Ruedi2023_6.jpg"));
            System.out.println(SourceImage.getCacheFileName("http://www.3roeders.de/OmasHaus/"));
            System.out.println(SourceImage.getCacheFileName("https://www.daenemark.citysam.de/fotos-daenemark-i/kopenhagen-3.jpg"));
            System.out.println(SourceImage.getCacheFileName("https://cdn.pixabay.com/photo/2020/04/25/11/56/metro-5090499_1280.jpg"));
            System.out.println(SourceImage.getCacheFileName("https://www.daenemark.citysam.de/fotos-daenemark-i/kopenhagen-3.jpg"));
            System.out.println(SourceImage.getCacheFileName("https://www.daenemark.citysam.de/fotos-daenemark-i/kopenhagen-4.jpg"));
        } catch (Throwable ex) {
            MiRoeIoUtil.logException("Test:", ex);
        }
    }
}
