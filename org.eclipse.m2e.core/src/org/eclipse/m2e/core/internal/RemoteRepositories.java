/*******************************************************************************
 * Copyright (c) 2026 Hannes Wellmann and others
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License 2.0
 * which accompanies this distribution, and is available at
 * https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *******************************************************************************/

package org.eclipse.m2e.core.internal;

import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.repository.RepositoryPolicy;

import org.apache.maven.model.Repository;


/**
 * Utility methods to create Maven Resolver {@link RemoteRepository remote repositories}.
 */
public final class RemoteRepositories {

  public static final String DEFAULT_LAYOUT = "default"; //$NON-NLS-1$

  private RemoteRepositories() {
  }

  /**
   * Converts the given model repository into a {@link RemoteRepository}. Mirrors, proxies and authentication configured
   * in the settings are <em>not</em> applied.
   *
   * @throws IllegalArgumentException if the id or url of the given repository is missing
   */
  public static RemoteRepository toRemoteRepository(Repository repository) {
    String id = repository.getId();
    String url = repository.getUrl();
    if(id == null || id.isBlank()) {
      throw new IllegalArgumentException("Repository identifier missing"); //$NON-NLS-1$
    }
    if(url == null || url.isBlank()) {
      throw new IllegalArgumentException("URL missing for repository " + id); //$NON-NLS-1$
    }
    String layout = repository.getLayout() != null ? repository.getLayout() : DEFAULT_LAYOUT;
    return new RemoteRepository.Builder(id, layout, url) //
        .setReleasePolicy(toRepositoryPolicy(repository.getReleases())) //
        .setSnapshotPolicy(toRepositoryPolicy(repository.getSnapshots())) //
        .build();
  }

  private static RepositoryPolicy toRepositoryPolicy(org.apache.maven.model.RepositoryPolicy policy) {
    boolean enabled = true;
    String updatePolicy = RepositoryPolicy.UPDATE_POLICY_DAILY;
    String checksumPolicy = RepositoryPolicy.CHECKSUM_POLICY_WARN;
    if(policy != null) {
      enabled = policy.isEnabled();
      if(policy.getUpdatePolicy() != null) {
        updatePolicy = policy.getUpdatePolicy();
      }
      if(policy.getChecksumPolicy() != null) {
        checksumPolicy = policy.getChecksumPolicy();
      }
    }
    return new RepositoryPolicy(enabled, updatePolicy, checksumPolicy);
  }
}
