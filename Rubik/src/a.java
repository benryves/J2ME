import java.util.Random;
import javax.microedition.lcdui.Canvas;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;

public final class a extends Canvas implements Runnable {
  int a = getHeight();
  
  int b = getWidth();
  
  int c = this.b >> 1;
  
  int d = this.a >> 1;
  
  int e = 0;
  
  int f = 0;
  
  int g = 0;
  
  int h = 0;
  
  Graphics i;
  
  Image j;
  
  int k;
  
  int l;
  
  int m;
  
  Thread n;
  
  int o = 90;
  
  int p = 0;
  
  int q = 0;
  
  boolean r = true;
  
  boolean s = false;
  
  int[] t = new int[] { 
      0, 3, 6, 9, 12, 15, 18, 21, 24, 28, 
      31, 34, 37, 40, 43, 46, 48, 51, 54, 57, 
      60, 63, 65, 68, 71, 73, 76, 78, 81, 83, 
      85, 88, 90, 92, 94, 96, 98, 100, 102, 104, 
      106, 108, 109, 111, 112, 114, 115, 117, 118, 119, 
      120, 121, 122, 123, 124, 124, 125, 126, 126, 127, 
      127, 127, 127, 127 };
  
  int[] u = new int[256];
  
  int v;
  
  long[][] w = new long[][] { { 0L, 0L, -256L }, { 0L, 0L, 256L }, { -256L, 0L, 0L }, { 256L, 0L, 0L }, { 0L, -256L, 0L }, { 0L, 256L, 0L } };
  
  long[] x = new long[3];
  
  long[][] y = new long[3][3];
  
  long[][] z = new long[3][3];
  
  long[][] A = new long[3][3];
  
  long[][] B = new long[3][3];
  
  long C = System.currentTimeMillis();
  
  int[][][] D = new int[6][3][3];
  
  int[] E = new int[] { 0, 2, 1, 3 };
  
  int[] F = new int[] { 16777215, 153, 39168, 16777062, 16737843, 13369344 };
  
  int G = 256;
  
  int[][] H = new int[this.G][2];
  
  int[][] I = new int[this.G][7];
  
  int J = 0;
  
  long[][] K = new long[4][3];
  
  long[][] L = new long[4][3];
  
  long[][] M = new long[3][3];
  
  public a() {
    if (this.b < this.a) {
      this.v = this.b << 8;
    } else {
      this.v = this.a << 8;
    } 
    this.j = Image.createImage(this.b, this.a);
    this.i = this.j.getGraphics();
    for (byte b1 = 0; b1 < 64; b1++) {
      this.u[b1] = this.t[b1];
      this.u[b1 + 64] = this.t[63 - b1];
      this.u[b1 + 128] = -this.t[b1];
      this.u[b1 + 192] = -this.t[63 - b1];
    } 
    Random random = new Random();
    byte b2;
    for (b2 = 1; b2 < 7; b2++) {
      for (byte b = 0; b < 9; b++) {
        boolean bool = false;
        while (!bool) {
          int i = Math.abs(random.nextInt()) % 3;
          int j = Math.abs(random.nextInt()) % 3;
          int k = Math.abs(random.nextInt()) % 6;
          if (this.D[k][i][j] == 0) {
            this.D[k][i][j] = b2;
            bool = true;
          } 
        } 
      } 
    } 
    for (b2 = 0; b2 < 6; b2++) {
      for (byte b = 0; b < 3; b++) {
        for (byte b3 = 0; b3 < 3; b3++)
          this.D[b2][b][b3] = this.D[b2][b][b3] - 1; 
      } 
    } 
    this.n = new Thread(this);
    this.n.start();
  }
  
  public final void run() {
    while (true) {
      a(System.currentTimeMillis());
      repaint();
      try {
        Thread.sleep(1L);
      } catch (InterruptedException interruptedException) {}
    } 
  }
  
  final void a(int paramInt) {
    int[] arrayOfInt = { this.D[0][0][paramInt], this.D[0][1][paramInt], this.D[0][2][paramInt] };
    byte b;
    for (b = 0; b < 3; b++) {
      for (byte b1 = 0; b1 < 3; b1++)
        this.D[this.E[b]][b1][paramInt] = this.D[this.E[b + 1]][b1][paramInt]; 
    } 
    for (b = 0; b < 3; b++)
      this.D[3][b][paramInt] = arrayOfInt[b]; 
    if (paramInt != 1) {
      b = 4;
      if (paramInt == 2)
        b = 5; 
      int[][] arrayOfInt1 = new int[3][3];
      for (byte b1 = 0; b1 < 2; b1++) {
        for (byte b2 = 0; b2 < 3; b2++) {
          for (byte b3 = 0; b3 < 3; b3++) {
            if (b1 == 0) {
              arrayOfInt1[b2][b3] = this.D[b][b2][b3];
            } else if (paramInt == 2) {
              this.D[b][2 - b3][b2] = arrayOfInt1[b2][b3];
            } else {
              this.D[b][b3][2 - b2] = arrayOfInt1[b2][b3];
            } 
          } 
        } 
      } 
    } 
  }
  
  final void a(long paramLong) {
    for (long l = this.C; l < paramLong; l += 15L) {
      this.e = a(this.e + this.g, 256);
      int i;
      if ((i = a(this.f + this.h, 256)) < 64 || i > 192)
        this.f = i; 
      if (this.p > 0)
        this.p--; 
      if (this.p < 0)
        this.p++; 
    } 
    this.C = paramLong;
  }
  
  final int a(int paramInt1, int paramInt2) {
    while (paramInt1 < 0)
      paramInt1 += paramInt2; 
    while (paramInt1 >= paramInt2)
      paramInt1 -= paramInt2; 
    return paramInt1;
  }
  
  final int b(int paramInt) {
    return this.u[a(paramInt, 256)];
  }
  
  final int c(int paramInt) {
    return b(paramInt + 64);
  }
  
  final void a(long[][] paramArrayOflong, int paramInt) {
    byte b;
    for (b = 0; b < 3; b++) {
      for (byte b1 = 0; b1 < 3; b1++)
        this.M[b][b1] = paramArrayOflong[b][b1]; 
    } 
    b(this.M, paramInt);
    for (b = 0; b < 3; b++) {
      for (byte b1 = 0; b1 < 3; b1++)
        this.M[b][b1] = paramArrayOflong[(b + 1) % 4][b1]; 
    } 
    for (b = 0; b < 3; b++) {
      long l = this.M[1][b];
      this.M[1][b] = this.M[2][b];
      this.M[2][b] = l;
    } 
    b(this.M, paramInt);
  }
  
  protected final void a(int paramInt1, int paramInt2, int paramInt3, int paramInt4, int paramInt5, int paramInt6, int paramInt7, int paramInt8) {
    if ((paramInt3 - paramInt1) * (paramInt6 - paramInt2) - (paramInt4 - paramInt2) * (paramInt5 - paramInt1) > 0) {
      this.I[this.J][0] = paramInt1;
      this.I[this.J][1] = paramInt2;
      this.I[this.J][2] = paramInt3;
      this.I[this.J][3] = paramInt4;
      this.I[this.J][4] = paramInt5;
      this.I[this.J][5] = paramInt6;
      this.I[this.J][6] = paramInt8;
      this.H[this.J][0] = this.J;
      this.H[this.J][1] = paramInt7;
      this.J++;
    } 
  }
  
  final void a(int[][] paramArrayOfint, int paramInt1, int paramInt2) {
    int i = paramInt1;
    int j = paramInt2;
    int k = paramArrayOfint[(paramInt1 + paramInt2) / 2][1];
    while (true) {
      while (paramArrayOfint[i][1] < k)
        i++; 
      while (paramArrayOfint[j][1] > k)
        j--; 
      if (i <= j) {
        for (byte b = 0; b < 2; b++) {
          int m = paramArrayOfint[i][b];
          paramArrayOfint[i][b] = paramArrayOfint[j][b];
          paramArrayOfint[j][b] = m;
        } 
        i++;
        j--;
      } 
      if (i > j) {
        if (paramInt1 < j)
          a(paramArrayOfint, paramInt1, j); 
        if (i < paramInt2)
          a(paramArrayOfint, i, paramInt2); 
        return;
      } 
    } 
  }
  
  protected final void b(long[][] paramArrayOflong, int paramInt) {
    long l1 = paramArrayOflong[1][0] - paramArrayOflong[0][0];
    long l2 = paramArrayOflong[1][1] - paramArrayOflong[0][1];
    long l3 = paramArrayOflong[2][0] - paramArrayOflong[0][0];
    long l4 = paramArrayOflong[2][1] - paramArrayOflong[0][1];
    long l5 = l2 * l3 - l1 * l4;
    int i = 0;
    if (paramArrayOflong[0][2] > 0L && paramArrayOflong[1][2] > 0L && paramArrayOflong[2][2] > 0L) {
      for (byte b = 0; b < 3; b++) {
        long l = paramArrayOflong[b][2] * 256L;
        paramArrayOflong[b][0] = this.c - paramArrayOflong[b][0] * this.v / l;
        paramArrayOflong[b][1] = this.d - paramArrayOflong[b][1] * this.v / l;
        i = (int)(i + paramArrayOflong[b][2]);
      } 
      a((int)paramArrayOflong[0][0], (int)paramArrayOflong[0][1], (int)paramArrayOflong[1][0], (int)paramArrayOflong[1][1], (int)paramArrayOflong[2][0], (int)paramArrayOflong[2][1], (int)(i * l5), paramInt);
    } 
  }
  
  protected final void paint(Graphics paramGraphics) {
    Graphics graphics = paramGraphics;
    (paramGraphics = this.i).setColor(0);
    paramGraphics.fillRect(0, 0, this.b, this.a);
    this.J = 0;
    b(this.e, this.A);
    a(this.f, this.B);
    a(this.A, this.B, this.y);
    if (this.p != 0) {
      if (this.q == 0) {
        b(this.e + this.p, this.A);
      } else {
        a(this.f + this.p, this.B);
      } 
      a(this.A, this.B, this.z);
    } 
    this.k = this.E[a(a(this.e + 32, 256) >> 6, 4)];
    this.l = a(this.e - 32, 256) % 64 / 24;
    paramGraphics.setColor(16777215);
    this.f = a(this.f, 256);
    if (this.f < 32 || this.f > 224) {
      this.m = a(this.f - 32, 256) % 64 / 24;
    } else if (this.f > 192) {
      this.m = 0;
    } else {
      this.m = 2;
    } 
    byte b = 0;
    while (b < 6) {
      for (byte b1 = -1; b1 < 2; b1 += 2) {
        int j = b1 * 100;
        for (byte b2 = -1; b2 < 2; b2++) {
          int k = b2;
          if (b == 2 || b == 3)
            k *= -1; 
          k++;
          int m = b1 * b2 * 64 - 26;
          int n = b1 * b2 * 64 + 26;
          byte b3 = -1;
          while (true) {
            boolean bool;
            if (b3 < 2) {
              if (this.p != 0)
                if (this.q != 0 || (b3 + 1 != this.m && (this.m != 0 || b != 4) && (this.m != 2 || b != 5))) {
                  if (this.q == 1);
                } else {
                
                }  
            } else {
              break;
            } 
          } 
        } 
        b++;
      } 
    } 
    a(this.H, 0, this.J >> 1);
    for (int i = this.J - 1; i >= 0; i--) {
      int j = this.H[i][0];
      paramGraphics.setColor(this.I[j][6]);
      a(paramGraphics, this.I[j][0], this.I[j][1], this.I[j][2], this.I[j][3], this.I[j][4], this.I[j][5]);
    } 
    graphics.drawImage(this.j, 0, 0, 20);
  }
  
  final void a(long[] paramArrayOflong1, long[] paramArrayOflong2, long[][] paramArrayOflong) {
    for (byte b = 0; b < 3; b++)
      paramArrayOflong2[b] = (paramArrayOflong1[0] * paramArrayOflong[0][b] + paramArrayOflong1[1] * paramArrayOflong[1][b] + paramArrayOflong1[2] * paramArrayOflong[2][b]) / 512L; 
  }
  
  final void a(int paramInt, long[][] paramArrayOflong) {
    paramArrayOflong[0][0] = 127L;
    paramArrayOflong[0][1] = 0L;
    paramArrayOflong[0][2] = 0L;
    paramArrayOflong[1][0] = 0L;
    paramArrayOflong[1][1] = c(paramInt);
    paramArrayOflong[1][2] = -b(paramInt);
    paramArrayOflong[2][0] = 0L;
    paramArrayOflong[2][1] = b(paramInt);
    paramArrayOflong[2][2] = c(paramInt);
  }
  
  final void b(int paramInt, long[][] paramArrayOflong) {
    paramArrayOflong[0][0] = c(paramInt);
    paramArrayOflong[0][1] = 0L;
    paramArrayOflong[0][2] = b(paramInt);
    paramArrayOflong[1][0] = 0L;
    paramArrayOflong[1][1] = 128L;
    paramArrayOflong[1][2] = 0L;
    paramArrayOflong[2][0] = -b(paramInt);
    paramArrayOflong[2][1] = 0L;
    paramArrayOflong[2][2] = c(paramInt);
  }
  
  final void a(long[][] paramArrayOflong1, long[][] paramArrayOflong2, long[][] paramArrayOflong3) {
    for (byte b = 0; b < 3; b++) {
      for (byte b1 = 0; b1 < 3; b1++)
        paramArrayOflong3[b][b1] = (paramArrayOflong1[b][0] * paramArrayOflong2[0][b1] + paramArrayOflong1[b][1] * paramArrayOflong2[1][b1] + paramArrayOflong1[b][2] * paramArrayOflong2[2][b1]) / 128L; 
    } 
  }
  
  protected final void keyPressed(int paramInt) {
    if (this.p == 0) {
      int i;
      if ((i = getGameAction(paramInt)) == 9)
        return; 
      if (i == 10) {
        this.r = !this.r;
        return;
      } 
      if (i == 2) {
        if (this.s) {
          a(this.m);
          this.p = -63;
          this.q = 0;
          return;
        } 
        this.g = 1;
        return;
      } 
      if (i == 5) {
        if (this.s) {
          for (byte b = 0; b < 3; b++)
            a(this.m); 
          this.p = 63;
          this.q = 0;
          return;
        } 
        this.g = -1;
        return;
      } 
      if (i == 1) {
        this.h = -1;
        return;
      } 
      if (i == 6) {
        this.h = 1;
        return;
      } 
      if (i == 8)
        this.s = true; 
    } 
  }
  
  protected final void keyReleased(int paramInt) {
    int i;
    if ((i = getGameAction(paramInt)) == 1 || i == 6) {
      this.h = 0;
      return;
    } 
    if (i == 2 || i == 5) {
      this.g = 0;
      return;
    } 
    if (i != 9) {
      if (i == 10)
        return; 
      if (i == 8)
        this.s = false; 
    } 
  }
  
  protected final void a(Graphics paramGraphics, int paramInt1, int paramInt2, int paramInt3, int paramInt4, int paramInt5, int paramInt6) {
    paramGraphics.drawLine(paramInt1, paramInt2, paramInt3, paramInt4);
    paramGraphics.drawLine(paramInt1, paramInt2, paramInt5, paramInt6);
    paramGraphics.drawLine(paramInt5, paramInt6, paramInt3, paramInt4);
    if (this.r) {
      if (paramInt6 < paramInt4) {
        int n = paramInt3;
        paramInt3 = paramInt5;
        paramInt5 = n;
        n = paramInt4;
        paramInt4 = paramInt6;
        paramInt6 = n;
      } 
      if (paramInt6 < paramInt2) {
        int n = paramInt1;
        paramInt1 = paramInt5;
        paramInt5 = n;
        n = paramInt2;
        paramInt2 = paramInt6;
        paramInt6 = n;
      } 
      if (paramInt4 < paramInt2) {
        int n = paramInt1;
        paramInt1 = paramInt3;
        paramInt3 = n;
        n = paramInt2;
        paramInt2 = paramInt4;
        paramInt4 = n;
      } 
      int i = 0;
      int j = 0;
      int k = paramInt5 - paramInt1 << 16;
      int m;
      if ((m = paramInt6 - paramInt2) != 0)
        j = k / m; 
      if (paramInt2 != paramInt4) {
        int n = paramInt3 - paramInt1 << 16;
        int i1 = paramInt4 - paramInt2;
        int i2 = 0;
        if (i1 != 0)
          i2 = n / i1; 
        for (int i3 = paramInt2; i3 < paramInt4; i3++) {
          i = i3 - paramInt2;
          if (i3 >= 0 && i3 < this.a) {
            int i4 = paramInt1 + (i * i2 >> 16);
            int i5 = paramInt1 + (i * j >> 16);
            paramGraphics.drawLine(i4, i3, i5, i3);
          } 
        } 
      } 
      if (paramInt6 != paramInt4) {
        int n = paramInt5 - paramInt3 << 16;
        int i1 = paramInt6 - paramInt4;
        int i2 = 0;
        if (i1 != 0)
          i2 = n / i1; 
        for (int i3 = paramInt4; i3 < paramInt6; i3++) {
          int i4 = i3 - paramInt4;
          i++;
          if (i3 >= 0 && i3 < this.a) {
            int i5 = paramInt3 + (i4 * i2 >> 16);
            int i6 = paramInt1 + (i * j >> 16);
            paramGraphics.drawLine(i5, i3, i6, i3);
          } 
        } 
      } 
    } 
  }
}


/* Location:              D:\Documents\Desktop\J2ME\Rubik\Rubik.jar!\a.class
 * Java compiler version: 2 (46.0)
 * JD-Core Version:       1.1.3
 */