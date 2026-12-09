import 'bootstrap/dist/css/bootstrap.min.css';

// fortawesome
import { dom, library } from '@fortawesome/fontawesome-svg-core';
import {
    faAnglesLeft,
    faAnglesRight,
    faBackward,
    faBars,
    faBookmark,
    faChartSimple,
    faCheck,
    faChevronLeft,
    faChevronRight,
    faCogs,
    faGear,
    faIdCard,
    faListCheck,
    faPlayCircle,
    faPlus,
    faRss,
    faScrewdriverWrench,
    faSearch,
    faStepBackward,
    faSyncAlt,
    faTh,
    faWrench,
} from '@fortawesome/free-solid-svg-icons';

import { faYoutube } from '@fortawesome/free-brands-svg-icons';
import 'gridjs/dist/theme/mermaid.css';

import hideModifier from '@popperjs/core/lib/modifiers/hide';

import axios from 'axios';

import ElementEvent from '../../events/elementEvent';
import AddSiteEvent from '../../events/modal/addSiteEvent';
import ExportOpml from '../../events/exportOpml';
import ImportOpml from '../../events/modal/importOpml';
import GridLayoutChgEvent from '../../events/gridLayoutChgEvent';

import PlaySound from '../../events/playSound';
import TranslationEnJp from '../../events/translationEnJpEvent';
import ReadDispListEvent from '../../events/readDispListEvent';
import GaleWingGrid from './galeWingGrid';
import TitleListEvent from '../../events/markdown/titleListEvent';
import AxiosSetting from '../../setting/AxiosSetting';
import ReadAllShowFeed from '../../events/readAllShowFeed';
import UpdateFeed from '../../events/updateFeed';
import GaleWingApi from '../../api/galeWingApi';

library.add(
    faBars,
    faCheck,
    faSyncAlt,
    faPlus,
    faWrench,
    faTh,
    faIdCard,
    faCogs,
    faStepBackward,
    faBookmark,
    faPlayCircle,
    faBackward,
    faYoutube,
    faSearch,
    faListCheck,
    faAnglesRight,
    faChevronRight,
    faAnglesLeft,
    faChevronLeft,
    faRss,
    faChartSimple,
    faGear,
    faScrewdriverWrench,
);
dom.watch();


window.onload = async () => {
    // サイドバー初期化
    setupSidebar();

    // axiosのヘッダー設定
    axios.defaults.headers.common = AxiosSetting.header;

    // grid初期化
    const galeWingGrid = GaleWingGrid.getInstance();
    const api = GaleWingApi.getInstance();
    const res = await api.getFeedList();
    galeWingGrid.setupGrid(res.data);

    // init event
    setupEvent();
};

function setupEvent() {
    new ElementEvent(new AddSiteEvent()).setup('click', document.getElementById('addSite'));
    new ElementEvent(new ExportOpml()).setup('click', document.getElementById('exportOpml'));
    new ElementEvent(new ImportOpml()).setup('click', document.getElementById('importOpml'));
    new ElementEvent(new GridLayoutChgEvent()).setup(
        'click',
        document.getElementById('gridLayoutItem'),
    );

    new ElementEvent(new TranslationEnJp()).setup(
        'click',
        document.getElementById('translationEnJp'),
    );

    new ElementEvent(new ReadDispListEvent()).setup('click', document.getElementById('checkList'));

    new ElementEvent(new TitleListEvent()).setup('click', document.getElementById('mdTitleList'));

    const ps = setupPlayer();
    new ElementEvent(ps).setup('click', document.getElementById('playTitle'));

    new ElementEvent(new ReadAllShowFeed()).setup('click', document.getElementById('readAllShowFeed'));

    const uuid = new URLSearchParams(window.location.search).get("uuid");
    new ElementEvent(new UpdateFeed(uuid, GaleWingGrid.getInstance().gridApi)).setup('click', document.getElementById('updateFeed'));
}

function setupPlayer() {
    const ps = new PlaySound();
    ps.setTalking(async () => {
        const rssLinks = document.getElementsByClassName('rss-link');

        await Array.from(rssLinks).reduce((promise, rssLink) => {
            return promise.then(async () => {
                await ps.genAudio(rssLink.textContent);
            });
        }, Promise.resolve());
    });

    return ps;
}

/**
 * サイドバー初期化
 */
function setupSidebar() {
    // toggleボタンをセレクト
    const sidebarToggler = document.getElementById('sidebarToggler');

    // 表示状態用の変数
    let showSidebar = true;
    const sidemenu = document.getElementById('sidemenu');
    const mainContent = document.getElementById('mainContent');

    // イベント追加
    sidebarToggler?.addEventListener('click', () => {
        // 表示状態判別
        if (showSidebar) {
            sidemenu?.classList.add('is-close');
            sidemenu?.classList.remove('col-md-3');
            mainContent?.classList.add('wideMainContent');
            mainContent?.classList.remove('col-md-9');
            showSidebar = false;
        } else {
            sidemenu?.classList.remove('is-close');
            sidemenu?.classList.add('col-md-3');
            mainContent?.classList.remove('wideMainContent');
            mainContent?.classList.add('col-md-9');
            showSidebar = true;
        }
    });
}

export default { hideModifier };
