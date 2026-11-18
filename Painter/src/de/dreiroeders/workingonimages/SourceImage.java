package de.dreiroeders.workingonimages;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;

import javax.imageio.ImageIO;

import de.dreiroeders.net.HttpFile;
import de.dreiroeders.io.MiRoeIoUtil;


public class SourceImage {
	
	public static String[] splitDirNames(String pathName) {
		if (pathName == null) {
			return new String[]{"."};
		} else {
			return pathName.split("[\\\\/]");
		}
	}
	
	private String m_srcFileName;
	private BufferedImage m_image;
	private Rectangle m_srcRect;
	private int m_iStatus;
	
	public static synchronized BufferedImage ImageIO_read(File inFile) throws IOException {
		return ImageIO.read(inFile);
	}
	
	public SourceImage(File srcFile) {
		m_srcFileName = srcFile.getAbsolutePath();
		m_iStatus = 0;
	}

	public SourceImage(String srcFileName) {
		m_srcFileName = srcFileName;
		m_iStatus = 0;
	}

	public SourceImage(BufferedImage image) {
		m_image = image;
		m_iStatus = 1;
	}

	public void setSourceBounds(Rectangle rect) {
		m_srcRect = rect;
		m_image = null;
	}
	
	public BufferedImage getImage() {
		if (m_image == null && m_srcFileName != null) {
			setImageFromSrcName();
		}
		return m_image;
	}
	
	public boolean isOk() {
		if (m_iStatus > 0) {
			return true;
		} else
		if (m_iStatus < 0) {
			return false;
		} else
		if (m_srcFileName == null || m_srcFileName.length() <= 0) {
			return false;
		} else {
			if (m_image == null) {
				setImageFromSrcName();
			}
		}
		return m_iStatus > 0;
	}
	
	public int getWidth() {
		return getImage().getWidth();
	}
	
	public int getHeight() {
		return getImage().getHeight();
	}
	
	private static class SrcDir {
		public File mDir;
		public boolean m_bExists;
		
		public SrcDir(String strDirName) {
			mDir = new File(strDirName);
			m_bExists = mDir.exists();
			System.out.println("Directory "+ mDir.getAbsolutePath()
			       + (m_bExists ? "" : " does not") +" exist"+ (m_bExists ? "s" : "")+"." );
		}
	} /* end class SrcDir */
	
	private static ArrayList<SrcDir> sSrcDirs;
	
	private void initSrcDirs() {
		sSrcDirs = new ArrayList</*SrcDir*/>(3);
		sSrcDirs.add(new SrcDir("PhotoCalendar"));
		sSrcDirs.add(new SrcDir("Bilder"));
		sSrcDirs.add(new SrcDir("C:\\Users\\MiRoe\\Pictures"));
	}
	
	private static int nCurrentNumber = 1000;
	
	public static synchronized int getNextNumber() {
		return ++nCurrentNumber;
	}

	public static File loadFile(String internetAddr) throws Exception {
		File retVal = new File(getCacheFileName(internetAddr));
		if (!retVal.exists()) {
			HttpFile.HttpToFile(internetAddr, retVal, 10);
		}
		return retVal;
	}

	@SuppressWarnings("ReassignedVariable")
	public static String getCacheFileName(/* NotNull: */ String internetAddr) {
		File cacheDir = new File("cache");
		cacheDir.mkdir();
		StringBuilder retVal = new StringBuilder(64);
		retVal.append("cache/");
		StringBuilder fileExt = new StringBuilder();
		int iSrc = 0;
		if (internetAddr.startsWith("http://")) {
			iSrc = "http://".length();
		}
		if (internetAddr.startsWith("https://")) {
			iSrc = "https://".length();
		}
		if (internetAddr.startsWith("www.", iSrc)) {
			iSrc += "www.".length();
		}
		int iLastPoint = -1;
		boolean bAddedUnderLine = false;
        while (iSrc < internetAddr.length()) {
			char s1 = internetAddr.charAt(iSrc);
			if (Character.isLetterOrDigit(s1)) {
				if (iLastPoint < 0) {
					if (retVal.length() < 16) {
						retVal.append(s1);
						bAddedUnderLine = false;
					}
				} else {
					if (fileExt.length() < 8) {
						fileExt.append(s1);
						bAddedUnderLine = false;
					}
				}
			} else
			if (s1 == '.') {
				iLastPoint = iSrc;
				if (!fileExt.isEmpty() && retVal.length() + fileExt.length() <= 29) {
					retVal.append('_').append(fileExt);
					bAddedUnderLine = false;
				}
				fileExt.setLength(0);
			} else
			if (!bAddedUnderLine) {
				if (iLastPoint < 0) {
					if (retVal.length() < 29) {
						retVal.append('_');
						bAddedUnderLine = true;
					}
				} else {
					if (fileExt.length() < 8) {
						fileExt.append('_');
						bAddedUnderLine = true;
					}
				}
			}
            iSrc++;
        }
		if (!bAddedUnderLine) {
			retVal.append('_');
		}
		addMsgDigest(internetAddr, retVal);
		if (!fileExt.isEmpty()) {
			retVal.append('.').append(fileExt);
		}
        return retVal.toString();
	}

	/* Creates a MD5 message digest from strIn.
	   Then message digest will be added to the second parameter toAddMsgDigest.
	   This message digest is Base32 coded, to make it human readable */
	public static void addMsgDigest(String strIn, /* Out: */ StringBuilder toAddMsgDigest) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
			byte [] inDigest = strIn.getBytes();
			byte [] retValDig =	md.digest(inDigest);
			getBase32String(retValDig, toAddMsgDigest);
		} catch (NoSuchAlgorithmException ex) {
            MiRoeIoUtil.logException("problem with MD5 algorithm", ex);
			toAddMsgDigest.append("00");
        }
    }

	public static void getBase32String(byte[] inBytes, StringBuilder result) {
		for (int iB = 0; iB < inBytes.length*8; iB+=5) {
			int iB1 = iB & 7;
			int iB2 = iB >> 3;
			byte b1;
			if (iB1 <= 3) {
				b1 = (byte)((inBytes[iB2] >> (3-iB1)) & 0x1F);
			} else {
				b1 = (byte)((inBytes[iB2] << (iB1-3)) & 0x1F);
				if (iB2 < inBytes.length-1) {
					b1 |= (byte)((inBytes[iB2+1] >> (11-iB1)) & (0x1F >> (8-iB1)));
				}
			}
			result.append(getBase32Char(b1));
		}
	}

	public static char getBase32Char(int byte1) {
		if (0 <= byte1 && byte1 < 26) {
			return (char) (byte1 + 'A');
		} else {
			return (char) (byte1 - 26 + '2');
		}
	}

	private void setImageFromSrcName() {
		if (m_srcFileName == null) {
			m_iStatus = -1;
			writeFilePaths("null = 0");
		} else
		if (m_srcFileName.contains("://")) {
			File loadedFile = null;
			try {
				loadedFile = loadFile(m_srcFileName);
				setImageFromSrcFileName(loadedFile);
			} catch (Exception ex) {
				MiRoeIoUtil.logException("Problem with "+m_srcFileName, ex);
				m_iStatus = -1;
				if (loadedFile != null && loadedFile.exists()) {
					try {
						loadedFile.delete();
					} catch (Exception ex2) {
						MiRoeIoUtil.logException("Problem with deleting " + m_srcFileName, ex2);
					}
				}
				writeFilePaths(m_srcFileName);
				MiRoesDraw.diagOut(m_image);
			}
		} else {
			setImageFromSrcFileName(new File(m_srcFileName));
		}
	}
	
	private void setImageFromSrcFileName(File inFile) {
		if (sSrcDirs == null) {
			initSrcDirs();
		}
		if (!inFile.exists()) {
			String[] names = splitDirNames(inFile.getAbsolutePath());
			for (int iP = 0; iP < names.length && !inFile.exists(); ++iP) {
				for (int iS = 0; iS < sSrcDirs.size() && !inFile.exists(); ++iS) {
					if (sSrcDirs.get(iS).m_bExists) {
						File dir = sSrcDirs.get(iS).mDir;
						for (int iD = iP; iD < names.length-1 && dir.exists(); ++iD) {
							dir = new File(dir, names[iD]);
						}
						if (dir.exists()) {
							inFile = new File(dir, names[names.length-1]);
							if (!inFile.exists()) {
								inFile = new File(dir, names[names.length-1]+".png");
							}
							if (!inFile.exists()) {
								inFile = new File(dir, names[names.length-1]+".jpg");
							}
						}
					}
				}
			}
		} /* end if (!inFile.exists()) */
		if (inFile.exists()) {
			System.out.println("\""+ m_srcFileName +"\" mapped to \""+ inFile.getAbsolutePath() +"\"");
			try {
			    m_image = ImageIO_read(inFile);
			    m_iStatus = m_image != null && m_image.getWidth() >= 1 && m_image.getWidth() >= 1 ? +1 : -1;
			    if (m_srcRect != null && m_image != null) {
			    	m_image = m_image.getSubimage(m_srcRect.x, m_srcRect.y, m_srcRect.width, m_srcRect.height);
			    }
			} catch (Exception ex) {
				MiRoeIoUtil.logException("Problem with "+m_srcFileName, ex);
				m_iStatus = -1;
				if (m_srcRect != null) {
					m_image = new BufferedImage(m_srcRect.width, m_srcRect.height, BufferedImage.TYPE_3BYTE_BGR);						
				} else {
					m_image = new BufferedImage(1000, 700, BufferedImage.TYPE_3BYTE_BGR);
				}
				Graphics2D painter = m_image.createGraphics();
				painter.setColor(Color.LIGHT_GRAY);
				painter.fillRect(0, 0, m_image.getWidth(), m_image.getHeight());
				String strEx = ex.getMessage();
				if (strEx == null || strEx.length() < 5) {
					strEx = ex.toString();
				}
				int h2 = m_image.getHeight()/2;
				MiRoesDraw.drawText(strEx, Color.RED, "Arial", 0, painter, 0, 0, m_image.getWidth(), h2);
				MiRoesDraw.drawText(m_srcFileName, Color.RED, "Arial", 0, painter, 0, h2, m_image.getWidth(), h2);
				painter.dispose();
			}
		} else {
			writeFilePaths(m_srcFileName);
		} /* end if (!inFile.exists()) */
	}

	private void writeFilePaths(String inFile) {
		if (m_image == null) {
			if (m_srcRect != null) {
				m_image = new BufferedImage(m_srcRect.width, m_srcRect.height, BufferedImage.TYPE_3BYTE_BGR);						
			} else {
				m_image = new BufferedImage(1000, 700, BufferedImage.TYPE_3BYTE_BGR);
			}
		}
		Graphics2D painter = m_image.createGraphics();
		painter.setColor(Color.LIGHT_GRAY);
		painter.fillRect(0, 0, m_image.getWidth(), m_image.getHeight());
		String[] pathes = splitDirNames(inFile);
		int tHeight = m_image.getHeight()/pathes.length;
		for (int iY = 0; iY < pathes.length; ++iY) {
			StringBuilder pat1 = new StringBuilder();
			for (int iS = iY; iS < pathes.length; ++iS) {
				if (iS > iY) {
					pat1.append('/');
				}
				pat1.append(pathes[iS]);
			}
			int y1 = m_image.getHeight()*iY/pathes.length;
			Color col = new Color((iY&4)*32, (iY&2)*64, (iY&1)*128);
			MiRoesDraw.drawText(pat1.toString(), col, "times", 0, painter, 0, y1, m_image.getWidth(), tHeight);
		}
		painter.dispose();
	}

	@Override
	public String toString() {
		StringBuilder res = new StringBuilder();
		if (m_srcFileName == null) {
			res.append("null");
		} else {
			res.append("\"");
			res.append(m_srcFileName);
			res.append("\" /* ");
		}
		if (m_image == null) {
			res.append("null */");
		} else {
			res.append("[");
			res.append(getWidth());
			res.append("x");
			res.append(getHeight());
			res.append("] */");
		}
		return res.toString();
	}
	
	
}
