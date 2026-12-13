/*
 * Copyright 2024-2026 Pavel Castornii.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.techsenger.shellfx.devtools.registrars;

import com.techsenger.shellfx.base.registrar.AbstractRegistrar;
import com.techsenger.shellfx.base.registries.BundleRegistry;
import com.techsenger.shellfx.devtools.i18n.DevtoolsBundle;
import java.util.ResourceBundle;

/**
 * Registers the bundle with the texts of the components of the devtools module.
 *
 * @author Pavel Castornii
 */
public class DevtoolsBundleRegistrar extends AbstractRegistrar<BundleRegistry> {

    public DevtoolsBundleRegistrar(BundleRegistry registry) {
        super(registry);
    }

    @Override
    public void register() {
        var bundle = ResourceBundle.getBundle(DevtoolsBundle.class.getPackageName() + ".devtools");
        addRegistration(getRegistry().register(DevtoolsBundle.class, bundle));
    }
}
