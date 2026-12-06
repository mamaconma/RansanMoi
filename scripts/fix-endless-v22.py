from pathlib import Path

def patch(path, replacements):
    p=Path(path); s=p.read_text(encoding='utf-8')
    for old,new in replacements:
        if old not in s:
            if new and new in s: continue
            raise SystemExit(f'Unexpected source: {path}: {old[:90]}')
        s=s.replace(old,new,1)
    p.write_text(s,encoding='utf-8')

patch('Engine.h', [
('    if(alive<=1)return 0;', '    if(alive<=0)return 0;\n    if(alive<10)return 2; /* Recover even when only the player remains. */'),
('static void update(Game*g,double dt){if(!g->occ||(!g->menu&&g->status!=PLAYING))return;', 'static void update(Game*g,double dt){if(g->status==WON&&g->s[0].alive)g->status=PLAYING; /* Legacy saves. */\nif(!g->occ||(!g->menu&&g->status!=PLAYING))return;'),
('if(!g->menu&&g->alive>1){if(randomN(g,100)<5)', 'if(!g->menu&&g->alive>0&&g->status==PLAYING){if(g->alive>1&&randomN(g,100)<5)'),
('int joins=botJoinCount(g->alive,g->refilling,g->spawnTick);for(int i=1;i<SNAKES&&joins>0&&g->alive<SNAKES;i++)if(!g->s[i].alive&&!g->s[i].remote){if(newSnake(g,i)){g->respawns++;joins--;}}}}if(!g->menu&&!g->networkLive&&g->status==PLAYING&&g->s[0].alive&&g->alive==1)g->status=WON;}', 'int joins=botJoinCount(g->alive,g->refilling,g->spawnTick),attempts=0;for(int i=1;i<SNAKES&&joins>0&&g->alive<800&&attempts<8;i++)if(!g->s[i].alive&&!g->s[i].remote){attempts++;if(newSnake(g,i)){g->respawns++;joins--;}}}} /* Endless survival: no last-snake victory. */}')
])
patch('main.m', [
('else if((g.status==DEAD||g.status==WON)){[self saveRound];screen=RESULT;[self syncMusic];[self playSound:g.status==WON?204:203];}', 'else if(g.status==DEAD){[self saveRound];screen=RESULT;[self syncMusic];[self playSound:203];}'),
('g.status==WON?@"CHIẾN THẮNG":@"KẾT THÚC"','@"KẾT THÚC"')
])
patch('test_v14.c', [('assert(!botJoinCount(1,1,24)&&!botJoinCount(800,0,24));','assert(botJoinCount(1,1,24)==2&&!botJoinCount(800,0,24));')])
