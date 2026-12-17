import React, { useEffect, useId, useState } from 'react';
import { getAssetLocations } from '../../api/assets';

const AssetLocationInput = ({ value, onChange }) => {
    const listId = useId();
    const [locations, setLocations] = useState([]);
    const [failed, setFailed] = useState(false);

    useEffect(() => {
        let active = true;
        getAssetLocations()
            .then((items) => { if (active) setLocations(items); })
            .catch(() => { if (active) setFailed(true); });
        return () => { active = false; };
    }, []);

    return <>
        <input type="text" name="location" className="form-input" value={value || ''}
            onChange={onChange} list={listId} maxLength={255} aria-label="비치장소"
            placeholder="등록된 장소 검색 또는 직접 입력" />
        <datalist id={listId}>
            {locations.map((location) => <option key={location} value={location} />)}
        </datalist>
        {failed && <small role="status">장소 목록을 불러오지 못했습니다. 직접 입력하거나 페이지를 새로고침해주세요.</small>}
    </>;
};

export default AssetLocationInput;
