#include <assert.h>
#include "Engine.h"
int main(void){
    Game*g=calloc(1,sizeof *g);assert(g&&init(g,123,0,0,0));
    for(int i=1;i<SNAKES;i++)if(g->s[i].alive)die(g,i,-1);
    assert(g->alive==1&&g->status==PLAYING);
    g->s[0].stone=100;g->s[0].ghost=100;
    update(g,.05);assert(g->status==PLAYING&&g->alive==1);
    g->status=WON;update(g,.05);assert(g->status==PLAYING);
    g->spawnClock=.99;update(g,.05);assert(g->alive>1&&g->respawns>0&&g->status==PLAYING);
    assert(botJoinCount(1,1,1)==2&&botJoinCount(800,0,24)==0);
    g->s[0].ghost=0;die(g,0,-1);assert(g->status==DEAD||g->status==REVIVE);
    dispose(g);free(g);puts("PASS endless survival and AI respawn, legacy status, player death");
}
