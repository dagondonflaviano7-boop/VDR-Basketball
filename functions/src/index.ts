import {onValueUpdated} from "firebase-functions/v2/database";
import {initializeApp} from "firebase-admin/app";
import {getMessaging} from "firebase-admin/messaging";
initializeApp();
export const notifyGameStatus = onValueUpdated("/games/{gameId}/live/status", async e => {
 const before=e.data.before.val(), after=e.data.after.val(); if(before===after || !["live","finished"].includes(after)) return;
 await getMessaging().send({topic:`game_${e.params.gameId}`,notification:{title:after==="live"?"Game is LIVE":"Final score posted",body:"Open HoopLive for the latest score."},data:{gameId:e.params.gameId,status:after}});
});
