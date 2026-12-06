#define UNICODE
#define _UNICODE
#include <windows.h>
#include <stdint.h>
#include <stdio.h>

typedef struct { int x,y,layer,block,nextBlock; } PCState;
static PCState state={20,12,0,0,1};
static const int layers[3]={-30,0,15};
static int layerIndex=1;

static void folders(void){CreateDirectoryW(L"Auto Save",NULL);CreateDirectoryW(L"Save",NULL);CreateDirectoryW(L"Data",NULL);}
static void saveState(void){folders();FILE*f=_wfopen(L"Data\\pc_state.bin",L"wb");if(f){fwrite(&state,sizeof state,1,f);fclose(f);}}
static void loadState(void){folders();FILE*f=_wfopen(L"Data\\pc_state.bin",L"rb");if(f){PCState n;if(fread(&n,sizeof n,1,f)==1&&n.nextBlock>=1&&n.nextBlock<=1400)state=n;fclose(f);}for(int i=0;i<3;i++)if(layers[i]==state.layer)layerIndex=i;}
static void text(HDC dc,int x,int y,const wchar_t*s,COLORREF c){SetTextColor(dc,c);SetBkMode(dc,TRANSPARENT);TextOutW(dc,x,y,s,lstrlenW(s));}

static LRESULT CALLBACK WindowProc(HWND w,UINT m,WPARAM key,LPARAM lp){
    if(m==WM_CREATE){loadState();SetTimer(w,1,60000,NULL);return 0;}
    if(m==WM_TIMER){saveState();return 0;}
    if(m==WM_KEYDOWN){
        if(key=='W'||key==VK_UP)state.y--;
        if(key=='S'||key==VK_DOWN)state.y++;
        if(key=='A'||key==VK_LEFT)state.x--;
        if(key=='D'||key==VK_RIGHT)state.x++;
        if(key=='Q'&&layerIndex>0)state.layer=layers[--layerIndex];
        if(key=='E'&&layerIndex<2)state.layer=layers[++layerIndex];
        if(key=='B'){state.block=state.nextBlock;state.nextBlock=state.nextBlock%1400+1;}
        if(key==VK_F5)saveState();
        state.x=(state.x+40)%40;state.y=(state.y+24)%24;InvalidateRect(w,NULL,FALSE);return 0;
    }
    if(m==WM_PAINT){PAINTSTRUCT ps;HDC dc=BeginPaint(w,&ps);RECT r;GetClientRect(w,&r);HBRUSH bg=CreateSolidBrush(RGB(17,42,37));FillRect(dc,&r,bg);DeleteObject(bg);
        int cell=22,ox=24,oy=62;HPEN grid=CreatePen(PS_SOLID,1,RGB(54,88,76));HGDIOBJ oldPen=SelectObject(dc,grid);
        for(int x=0;x<=40;x++){MoveToEx(dc,ox+x*cell,oy,NULL);LineTo(dc,ox+x*cell,oy+24*cell);}for(int y=0;y<=24;y++){MoveToEx(dc,ox,oy+y*cell,NULL);LineTo(dc,ox+40*cell,oy+y*cell);}SelectObject(dc,oldPen);DeleteObject(grid);
        HBRUSH snake=CreateSolidBrush(RGB(120,214,91));RECT q={ox+state.x*cell+2,oy+state.y*cell+2,ox+(state.x+1)*cell-2,oy+(state.y+1)*cell-2};FillRect(dc,&q,snake);DeleteObject(snake);
        wchar_t line[256];wsprintfW(line,L"RẮN SĂN MỒI V22 PC · X=%d  Z=%d  Y=%d  Khối=%d/1400",state.x,state.y,state.layer,state.nextBlock);text(dc,24,20,line,RGB(241,226,184));
        text(dc,24,oy+24*cell+14,L"WASD/Phím mũi tên: đi · Q/E: đổi tầng · B: đặt/chuyển khối · F5: lưu · Auto Save mỗi 60 giây",RGB(202,225,204));
        EndPaint(w,&ps);return 0;}
    if(m==WM_DESTROY){saveState();PostQuitMessage(0);return 0;}
    return DefWindowProcW(w,m,key,lp);
}

int WINAPI wWinMain(HINSTANCE h,HINSTANCE old,PWSTR cmd,int show){
    (void)old;(void)cmd;WNDCLASSW wc={0};wc.lpfnWndProc=WindowProc;wc.hInstance=h;wc.lpszClassName=L"SnakeV22PC";wc.hCursor=LoadCursor(NULL,IDC_ARROW);wc.hIcon=LoadIcon(h,MAKEINTRESOURCE(101));if(!wc.hIcon)wc.hIcon=LoadIcon(NULL,IDI_APPLICATION);RegisterClassW(&wc);
    HWND w=CreateWindowExW(0,wc.lpszClassName,L"Rắn Săn Mồi V22 PC",WS_OVERLAPPEDWINDOW|WS_VISIBLE,CW_USEDEFAULT,CW_USEDEFAULT,960,670,NULL,NULL,h,NULL);
    if(!w)return 1;ShowWindow(w,show);MSG msg;while(GetMessageW(&msg,NULL,0,0)>0){TranslateMessage(&msg);DispatchMessageW(&msg);}return 0;
}
